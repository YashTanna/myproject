package com.Backend.Management.App.controller;

import com.Backend.Management.App.configurer.SecurityConfig;
import com.Backend.Management.App.dto.SalarySlipDto;
import com.Backend.Management.App.exception.GlobalExceptionHandler;
import com.Backend.Management.App.service.EmployeeService;
import com.Backend.Management.App.service.JwtService;
import com.Backend.Management.App.service.MyUserDetailService;
import com.Backend.Management.App.service.SalarySlipService;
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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SalarySlipController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class SalarySlipControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ===== Services =====
    @MockBean
    private SalarySlipService service;

    @MockBean
    private EmployeeService employeeService;

    // ===== Security Dependencies =====
    @MockBean
    private JwtService jwtService;

    @MockBean
    private MyUserDetailService myUserDetailService;

    @Nested
    class GenerateSalarySlipTests {
        @Test
        @WithMockUser(roles = {"ADMIN"})
        void shouldGenerateSalarySlip() throws Exception {
            // Using any() or specific values to ensure the mock matches the call
            when(service.generateSalarySlip(any(), anyLong(), anyInt(), anyInt()))
                    .thenReturn(new SalarySlipDto());

            mockMvc.perform(get("/salary-slip/generate/1")
                            .param("year", "2026")
                            .param("month", "2")
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk());
        }
    }

    @Nested
    class GetSalarySlipTests {
        @Test
        @WithMockUser(username = "emp@mail.com", roles = {"EMPLOYEE"})
        void shouldReturnSalarySlipsForEmployee() throws Exception {
            when(employeeService.getIdByEmail("emp@mail.com")).thenReturn(1L);
            when(service.getSalarySlipFromId(1L))
                    .thenReturn(List.of(new SalarySlipDto()));

            mockMvc.perform(get("/salary-slip/get")
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }
    }

    @Nested
    class DeleteSalarySlipTests {
        @Test
        @WithMockUser(roles = {"ADMIN"})
        void shouldDeleteSalarySlip() throws Exception {
            doNothing().when(service).deleteSalarySlip(1L);

            mockMvc.perform(delete("/salary-slip/delete/1")
                            .with(csrf()) // Required for non-GET requests if CSRF is enabled
                            .accept(MediaType.APPLICATION_JSON))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(content().string("Deleted Salary Slip."));
        }
    }
}