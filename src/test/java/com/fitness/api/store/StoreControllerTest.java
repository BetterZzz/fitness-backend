package com.fitness.api.store;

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

@WebMvcTest(StoreController.class)
class StoreControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private StoreService storeService;

    @Test
    void createsStore() throws Exception {
        StoreResponse response = new StoreResponse(storeFixture());
        when(storeService.create(any(StoreCreateRequest.class))).thenReturn(response);

        Map<String, String> request = new HashMap<String, String>();
        request.put("brandId", "brand_1");
        request.put("name", "上海静安旗舰店");
        request.put("code", "SH-JA-001");
        request.put("address", "上海市静安区南京西路 100 号");
        request.put("phone", "021-88889999");
        request.put("businessHours", "06:00-23:00");
        request.put("capacity", "300");
        request.put("status", "active");

        mockMvc.perform(post("/api/stores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("上海静安旗舰店"))
                .andExpect(jsonPath("$.data.code").value("SH-JA-001"))
                .andExpect(jsonPath("$.data.status").value("active"));
    }

    @Test
    void listsStoresWithFilters() throws Exception {
        StoreResponse first = new StoreResponse(storeFixture());
        Store secondStore = storeFixture();
        secondStore.setId(2L);
        secondStore.setName("上海浦东门店");
        secondStore.setCode("SH-PD-002");
        StoreResponse second = new StoreResponse(secondStore);

        when(storeService.list("静安", "active")).thenReturn(Arrays.asList(first, second));

        mockMvc.perform(get("/api/stores")
                        .param("name", "静安")
                        .param("status", "active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].name").value("上海静安旗舰店"))
                .andExpect(jsonPath("$.data[1].code").value("SH-PD-002"));

        verify(storeService).list("静安", "active");
    }

    @Test
    void updatesStore() throws Exception {
        Store updatedStore = storeFixture();
        updatedStore.setName("上海静安旗舰店升级店");
        StoreResponse response = new StoreResponse(updatedStore);
        when(storeService.update(eq(1L), any(StoreUpdateRequest.class))).thenReturn(response);

        Map<String, Object> request = new HashMap<String, Object>();
        request.put("brandId", "brand_1");
        request.put("name", "上海静安旗舰店升级店");
        request.put("code", "SH-JA-001");
        request.put("address", "上海市静安区南京西路 100 号");
        request.put("phone", "021-88889999");
        request.put("businessHours", "06:00-23:00");
        request.put("capacity", 320);
        request.put("status", "active");

        mockMvc.perform(put("/api/stores/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("上海静安旗舰店升级店"));
    }

    @Test
    void updatesStoreStatus() throws Exception {
        Store updatedStore = storeFixture();
        updatedStore.setStatus("inactive");
        StoreResponse response = new StoreResponse(updatedStore);
        when(storeService.updateStatus(eq(1L), any(StoreStatusUpdateRequest.class))).thenReturn(response);

        Map<String, String> request = new HashMap<String, String>();
        request.put("status", "inactive");

        mockMvc.perform(patch("/api/stores/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("inactive"));
    }

    private Store storeFixture() {
        Store store = new Store();
        store.setId(1L);
        store.setBrandId("brand_1");
        store.setName("上海静安旗舰店");
        store.setCode("SH-JA-001");
        store.setAddress("上海市静安区南京西路 100 号");
        store.setPhone("021-88889999");
        store.setBusinessHours("06:00-23:00");
        store.setCapacity(300);
        store.setStatus("active");
        store.setCreatedAt(LocalDateTime.now());
        store.setUpdatedAt(LocalDateTime.now());
        return store;
    }
}
