package com.fitness.api.store;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.Collections;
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
    void createsAndListsStores() throws Exception {
        StoreResponse response = new StoreResponse(storeFixture());
        when(storeService.create(any(StoreCreateRequest.class))).thenReturn(response);
        when(storeService.list()).thenReturn(Collections.singletonList(response));

        Map<String, String> request = new HashMap<String, String>();
        request.put("brandId", "brand_1");
        request.put("name", "上海静安旗舰店");
        request.put("address", "上海市静安区南京西路 100 号");
        request.put("phone", "021-88889999");

        mockMvc.perform(post("/api/stores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("上海静安旗舰店"))
                .andExpect(jsonPath("$.data.status").value("active"));

        mockMvc.perform(get("/api/stores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].name").value("上海静安旗舰店"));
    }

    private Store storeFixture() {
        Store store = new Store();
        store.setId(1L);
        store.setBrandId("brand_1");
        store.setName("上海静安旗舰店");
        store.setAddress("上海市静安区南京西路 100 号");
        store.setPhone("021-88889999");
        store.setStatus("active");
        store.setCreatedAt(LocalDateTime.now());
        store.setUpdatedAt(LocalDateTime.now());
        return store;
    }
}
