package com.fitness.api.order;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    @Test
    void createsOrder() throws Exception {
        when(orderService.create(any(OrderCreateRequest.class))).thenReturn(orderResponseFixture());

        Map<String, Object> request = new HashMap<String, Object>();
        request.put("memberId", 1);
        request.put("storeId", 1);
        request.put("businessType", "membership_card");
        request.put("paymentChannel", "wechat_pay");
        request.put("invoiceRequired", true);
        request.put("remark", "前台代客创建");
        request.put("items", Arrays.asList(itemRequest(1, 1), itemRequest(2, 2)));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.orderNo").value("ORD202606080001"))
                .andExpect(jsonPath("$.data.paymentStatus").value("unpaid"))
                .andExpect(jsonPath("$.data.items", hasSize(2)));
    }

    @Test
    void listsOrdersWithFilters() throws Exception {
        OrderResponse first = orderResponseFixture();
        OrderResponse second = orderResponseFixture();
        second.setId(2L);
        second.setOrderNo("ORD202606080002");
        second.setMemberName("李雷");

        when(orderService.list("ORD2026", 1L, "pending_payment", "unpaid")).thenReturn(Arrays.asList(first, second));

        mockMvc.perform(get("/api/orders")
                        .param("keyword", "ORD2026")
                        .param("storeId", "1")
                        .param("status", "pending_payment")
                        .param("paymentStatus", "unpaid"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].orderNo").value("ORD202606080001"))
                .andExpect(jsonPath("$.data[1].memberName").value("李雷"));

        verify(orderService).list("ORD2026", 1L, "pending_payment", "unpaid");
    }

    @Test
    void getsOrderDetail() throws Exception {
        when(orderService.getDetail(1L)).thenReturn(orderResponseFixture());

        mockMvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.orderNo").value("ORD202606080001"))
                .andExpect(jsonPath("$.data.memberName").value("韩梅梅"))
                .andExpect(jsonPath("$.data.items[0].productName").value("12 月会员卡"));
    }

    @Test
    void updatesOrderStatus() throws Exception {
        OrderResponse response = orderResponseFixture();
        response.setStatus("paid");
        response.setPaymentStatus("paid");
        response.setPaidAt(LocalDateTime.of(2026, 6, 8, 12, 30));
        when(orderService.updateStatus(eq(1L), any(OrderStatusUpdateRequest.class))).thenReturn(response);

        Map<String, String> request = new HashMap<String, String>();
        request.put("status", "paid");

        mockMvc.perform(patch("/api/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("paid"))
                .andExpect(jsonPath("$.data.paymentStatus").value("paid"));
    }

    private Map<String, Object> itemRequest(int productId, int quantity) {
        Map<String, Object> item = new HashMap<String, Object>();
        item.put("productId", productId);
        item.put("quantity", quantity);
        return item;
    }

    private OrderResponse orderResponseFixture() {
        OrderResponse response = new OrderResponse();
        response.setId(1L);
        response.setOrderNo("ORD202606080001");
        response.setMemberId(1L);
        response.setMemberName("韩梅梅");
        response.setMemberPhone("13800000001");
        response.setStoreId(1L);
        response.setStoreName("上海静安旗舰店");
        response.setBusinessType("membership_card");
        response.setTotalAmount(new BigDecimal("3998.00"));
        response.setPaymentChannel("wechat_pay");
        response.setPaymentStatus("unpaid");
        response.setRefundStatus("none");
        response.setStatus("pending_payment");
        response.setInvoiceRequired(Boolean.TRUE);
        response.setRemark("前台代客创建");
        response.setPaidAt(null);
        response.setUpdatedAt(LocalDateTime.of(2026, 6, 8, 10, 0));
        response.setItems(Arrays.asList(
                new OrderItemResponse(1L, 1L, "12 月会员卡", 1, new BigDecimal("1999.00"), new BigDecimal("1999.00")),
                new OrderItemResponse(2L, 2L, "季度体验卡", 2, new BigDecimal("999.50"), new BigDecimal("1999.00"))
        ));
        return response;
    }
}
