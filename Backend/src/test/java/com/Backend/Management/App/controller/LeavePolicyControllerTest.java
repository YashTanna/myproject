package com.Backend.Management.App.controller;

import com.Backend.Management.App.configurer.SecurityConfig;
import com.Backend.Management.App.exception.GlobalExceptionHandler;
import com.Backend.Management.App.model.LeavePolicy;
import com.Backend.Management.App.model.LeaveType;
import com.Backend.Management.App.service.JwtService;
import com.Backend.Management.App.service.LeavePolicyService;
import com.Backend.Management.App.service.MyUserDetailService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LeavePolicyController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class LeavePolicyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LeavePolicyService service;

    @MockBean
    private JwtService jwtService;
    @MockBean
    private MyUserDetailService myUserDetailService;


    @Nested
    class CreatePolicyTests {
        @Test
        @WithMockUser(roles = {"ADMIN"})
        void shouldCreateLeavePolicy() throws Exception {
            LeavePolicy policy = new LeavePolicy();
            policy.setLeaveType(LeaveType.CASUAL);
            policy.setDefaultDaysPerYear(12);

            when(service.createLeavePolicy(any())).thenReturn(policy);

            mockMvc.perform(post("/policy/add")
                            .with(csrf()) // Added for POST safety
                            .contentType(MediaType.APPLICATION_JSON)
                            .accept(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(policy)))
                    .andDo(print())
                    .andExpect(status().isOk());
        }
    }

    @Nested
    class ShowAllPolicyTests {
        @Test
        @WithMockUser(roles = {"EMPLOYEE"})
        void shouldReturnAllPolicies() throws Exception {
            when(service.showAllPolicy()).thenReturn(List.of(new LeavePolicy()));

            mockMvc.perform(get("/policy/show")
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print()) // Check logs to ensure 'Handler' is no longer null
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }
    }
}