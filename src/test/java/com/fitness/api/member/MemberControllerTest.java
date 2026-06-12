package com.fitness.api.member;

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
import java.time.LocalDate;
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

@WebMvcTest(MemberController.class)
class MemberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MemberService memberService;

    @Test
    void createsMember() throws Exception {
        MemberResponse response = new MemberResponse(memberFixture(), "上海静安旗舰店");
        when(memberService.create(any(MemberCreateRequest.class))).thenReturn(response);

        Map<String, Object> request = new HashMap<String, Object>();
        request.put("storeId", 1L);
        request.put("name", "李晨");
        request.put("phone", "13800138000");
        request.put("gender", "male");
        request.put("birthday", "1992-06-18");
        request.put("source", "抖音");
        request.put("tags", "减脂,私教意向");
        request.put("status", "active");

        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("李晨"))
                .andExpect(jsonPath("$.data.storeName").value("上海静安旗舰店"));
    }

    @Test
    void listsMembersWithFilters() throws Exception {
        MemberResponse first = new MemberResponse(memberFixture(), "上海静安旗舰店");
        Member secondMember = memberFixture();
        secondMember.setId(2L);
        secondMember.setName("王琳");
        secondMember.setPhone("13900139000");
        MemberResponse second = new MemberResponse(secondMember, "上海静安旗舰店");

        when(memberService.list("李", "active", 1L)).thenReturn(Arrays.asList(first, second));

        mockMvc.perform(get("/api/members")
                        .param("keyword", "李")
                        .param("status", "active")
                        .param("storeId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].phone").value("13800138000"))
                .andExpect(jsonPath("$.data[1].name").value("王琳"));

        verify(memberService).list("李", "active", 1L);
    }

    @Test
    void updatesMember() throws Exception {
        Member updatedMember = memberFixture();
        updatedMember.setTags("康复,高频到店");
        MemberResponse response = new MemberResponse(updatedMember, "上海静安旗舰店");
        when(memberService.update(eq(1L), any(MemberUpdateRequest.class))).thenReturn(response);

        Map<String, Object> request = new HashMap<String, Object>();
        request.put("storeId", 1L);
        request.put("name", "李晨");
        request.put("phone", "13800138000");
        request.put("gender", "male");
        request.put("birthday", "1992-06-18");
        request.put("source", "抖音");
        request.put("tags", "康复,高频到店");
        request.put("status", "active");

        mockMvc.perform(put("/api/members/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.tags").value("康复,高频到店"));
    }

    @Test
    void updatesMemberStatus() throws Exception {
        Member updatedMember = memberFixture();
        updatedMember.setStatus("inactive");
        MemberResponse response = new MemberResponse(updatedMember, "上海静安旗舰店");
        when(memberService.updateStatus(eq(1L), any(MemberStatusUpdateRequest.class))).thenReturn(response);

        Map<String, String> request = new HashMap<String, String>();
        request.put("status", "inactive");

        mockMvc.perform(patch("/api/members/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("inactive"));
    }

    private Member memberFixture() {
        Member member = new Member();
        member.setId(1L);
        member.setStoreId(1L);
        member.setName("李晨");
        member.setPhone("13800138000");
        member.setGender("male");
        member.setBirthday(LocalDate.of(1992, 6, 18));
        member.setSource("抖音");
        member.setTags("减脂,私教意向");
        member.setStatus("active");
        member.setCreatedAt(LocalDateTime.now());
        member.setUpdatedAt(LocalDateTime.now());
        return member;
    }
}
