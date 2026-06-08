package com.fitness.api.system;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SystemMetadataController.class)
@Import(SystemMetadataService.class)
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
