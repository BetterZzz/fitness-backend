package com.fitness.api.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fitness.api.lifecycle.LifecycleTransitionService;
import com.fitness.api.lifecycle.OrderStatus;
import com.fitness.api.member.Member;
import com.fitness.api.member.mapper.MemberMapper;
import com.fitness.api.order.mapper.OrderItemMapper;
import com.fitness.api.order.mapper.OrderMapper;
import com.fitness.api.product.CardProduct;
import com.fitness.api.product.CardProductStore;
import com.fitness.api.product.mapper.CardProductMapper;
import com.fitness.api.product.mapper.CardProductStoreMapper;
import com.fitness.api.store.Store;
import com.fitness.api.store.mapper.StoreMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private OrderItemMapper orderItemMapper;

    @Mock
    private MemberMapper memberMapper;

    @Mock
    private StoreMapper storeMapper;

    @Mock
    private CardProductMapper cardProductMapper;

    @Mock
    private CardProductStoreMapper cardProductStoreMapper;

    @Mock
    private LifecycleTransitionService lifecycleTransitionService;

    @InjectMocks
    private OrderService orderService;

    @Test
    void rejectsProductOutsideStoreScopeOnCreate() {
        when(memberMapper.selectById(1L)).thenReturn(memberFixture());
        when(storeMapper.selectById(1L)).thenReturn(storeFixture());
        when(cardProductMapper.selectById(1L)).thenReturn(productFixture());
        when(cardProductStoreMapper.selectList(any())).thenReturn(Collections.<CardProductStore>emptyList());

        OrderCreateRequest request = new OrderCreateRequest();
        request.setMemberId(1L);
        request.setStoreId(1L);
        request.setBusinessType("membership_card");
        request.setPaymentChannel("wechat_pay");
        request.setInvoiceRequired(Boolean.FALSE);
        request.setItems(Collections.singletonList(itemRequestFixture()));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> orderService.create(request));

        assertEquals("卡项不适用于当前门店", exception.getMessage());
        verify(orderMapper, never()).insert(any(Order.class));
    }

    @Test
    void rejectsInvalidStatusTransition() {
        Order order = orderFixture();
        order.setStatus("refunded");
        when(orderMapper.selectById(1L)).thenReturn(order);
        when(lifecycleTransitionService.canTransitionOrder(OrderStatus.REFUNDED, OrderStatus.PAID)).thenReturn(false);

        OrderStatusUpdateRequest request = new OrderStatusUpdateRequest();
        request.setStatus("paid");

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> orderService.updateStatus(1L, request));

        assertEquals("订单状态流转不合法", exception.getMessage());
        verify(orderMapper, never()).updateById(any(Order.class));
    }

    private OrderItemCreateRequest itemRequestFixture() {
        OrderItemCreateRequest request = new OrderItemCreateRequest();
        request.setProductId(1L);
        request.setQuantity(1);
        return request;
    }

    private Member memberFixture() {
        Member member = new Member();
        member.setId(1L);
        member.setStoreId(1L);
        member.setName("韩梅梅");
        member.setPhone("13800000001");
        member.setStatus("active");
        return member;
    }

    private Store storeFixture() {
        Store store = new Store();
        store.setId(1L);
        store.setBrandId("brand_default");
        store.setCode("SH-JA-001");
        store.setName("上海静安旗舰店");
        store.setAddress("上海市静安区南京西路 100 号");
        store.setPhone("021-88889999");
        store.setBusinessHours("06:00-23:00");
        store.setCapacity(300);
        store.setStatus("active");
        store.setCreatedAt(LocalDateTime.now());
        store.setUpdatedAt(LocalDateTime.now());
        return store;
    }

    private CardProduct productFixture() {
        CardProduct product = new CardProduct();
        product.setId(1L);
        product.setName("12 月会员卡");
        product.setType("membership_card");
        product.setPrice(new BigDecimal("1999.00"));
        product.setValidDays(365);
        product.setStatus("active");
        return product;
    }

    private Order orderFixture() {
        Order order = new Order();
        order.setId(1L);
        order.setOrderNo("ORD202606080001");
        order.setMemberId(1L);
        order.setStoreId(1L);
        order.setBusinessType("membership_card");
        order.setTotalAmount(new BigDecimal("1999.00"));
        order.setPaymentChannel("wechat_pay");
        order.setPaymentStatus("paid");
        order.setRefundStatus("none");
        order.setStatus("paid");
        order.setInvoiceRequired(Boolean.FALSE);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        return order;
    }
}
