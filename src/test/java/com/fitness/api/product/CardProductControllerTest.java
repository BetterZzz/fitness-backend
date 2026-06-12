package com.fitness.api.product;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

@WebMvcTest(CardProductController.class)
class CardProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CardProductService cardProductService;

    @Test
    void createsProduct() throws Exception {
        CardProductResponse response = new CardProductResponse(productFixture(), Arrays.asList(1L, 2L), Arrays.asList("上海静安旗舰店", "上海浦东门店"));
        when(cardProductService.create(any(CardProductCreateRequest.class))).thenReturn(response);

        Map<String, Object> request = new HashMap<String, Object>();
        request.put("name", "12 月会员卡");
        request.put("type", "membership_card");
        request.put("price", 1999);
        request.put("validDays", 365);
        request.put("benefits", "可使用器械区和团课预约");
        request.put("storeIds", Arrays.asList(1, 2));
        request.put("crossStore", true);
        request.put("reviewRequired", false);
        request.put("status", "active");

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("12 月会员卡"))
                .andExpect(jsonPath("$.data.storeNames", hasSize(2)));
    }

    @Test
    void listsProductsWithFilters() throws Exception {
        CardProductResponse first = new CardProductResponse(productFixture(), Arrays.asList(1L), Arrays.asList("上海静安旗舰店"));
        CardProduct secondProduct = productFixture();
        secondProduct.setId(2L);
        secondProduct.setName("体验次卡");
        secondProduct.setType("trial_card");
        CardProductResponse second = new CardProductResponse(secondProduct, Arrays.asList(1L), Arrays.asList("上海静安旗舰店"));

        when(cardProductService.list("卡", "membership_card", "active")).thenReturn(Arrays.asList(first, second));

        mockMvc.perform(get("/api/products")
                        .param("name", "卡")
                        .param("type", "membership_card")
                        .param("status", "active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].type").value("membership_card"))
                .andExpect(jsonPath("$.data[1].name").value("体验次卡"));

        verify(cardProductService).list("卡", "membership_card", "active");
    }

    @Test
    void updatesProduct() throws Exception {
        CardProduct updatedProduct = productFixture();
        updatedProduct.setBenefits("可使用器械区、团课预约和 2 次体测");
        updatedProduct.setCrossStore(Boolean.FALSE);
        updatedProduct.setReviewRequired(Boolean.TRUE);
        CardProductResponse response = new CardProductResponse(updatedProduct, Arrays.asList(1L), Arrays.asList("上海静安旗舰店"));
        when(cardProductService.update(eq(1L), any(CardProductUpdateRequest.class))).thenReturn(response);

        Map<String, Object> request = new HashMap<String, Object>();
        request.put("name", "12 月会员卡");
        request.put("type", "membership_card");
        request.put("price", 1999);
        request.put("validDays", 365);
        request.put("benefits", "可使用器械区、团课预约和 2 次体测");
        request.put("storeIds", Arrays.asList(1));
        request.put("crossStore", false);
        request.put("reviewRequired", true);
        request.put("status", "active");

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.reviewRequired").value(true));
    }

    @Test
    void updatesProductStatus() throws Exception {
        CardProduct updatedProduct = productFixture();
        updatedProduct.setStatus("inactive");
        CardProductResponse response = new CardProductResponse(updatedProduct, Arrays.asList(1L), Arrays.asList("上海静安旗舰店"));
        when(cardProductService.updateStatus(eq(1L), any(CardProductStatusUpdateRequest.class))).thenReturn(response);

        Map<String, String> request = new HashMap<String, String>();
        request.put("status", "inactive");

        mockMvc.perform(patch("/api/products/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("inactive"));
    }

    private CardProduct productFixture() {
        CardProduct product = new CardProduct();
        product.setId(1L);
        product.setName("12 月会员卡");
        product.setType("membership_card");
        product.setPrice(new BigDecimal("1999.00"));
        product.setValidDays(365);
        product.setBenefits("可使用器械区和团课预约");
        product.setCrossStore(Boolean.TRUE);
        product.setReviewRequired(Boolean.FALSE);
        product.setStatus("active");
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        return product;
    }
}
