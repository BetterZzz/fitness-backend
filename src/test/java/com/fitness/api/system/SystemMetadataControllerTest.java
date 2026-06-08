package com.fitness.api.system;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fitness.api.FitnessBackendApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(classes = FitnessBackendApplication.class)
@AutoConfigureMockMvc
class SystemMetadataControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsSystemMetadataForClientBootstrap() throws Exception {
        mockMvc.perform(get("/api/system/metadata"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.modules", hasSize(15)))
                .andExpect(jsonPath("$.data.modules", hasItem("会员管理")))
                .andExpect(jsonPath("$.data.roles", hasItem("总部管理员")))
                .andExpect(jsonPath("$.data.permissions", hasItem("member.read")));
    }
}
