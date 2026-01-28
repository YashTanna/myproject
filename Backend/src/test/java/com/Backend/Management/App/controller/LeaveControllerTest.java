package com.Backend.Management.App.controller;

import com.Backend.Management.App.configurer.JwtFilter;
import com.Backend.Management.App.configurer.SecurityConfig;
import com.Backend.Management.App.dto.*;
import com.Backend.Management.App.exception.GlobalExceptionHandler;
import com.Backend.Management.App.service.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LeaveController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class LeaveControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ===== Services =====
    @MockBean
    private LeaveRequestService service;
    @MockBean
    private LeaveApprovalService serviceApprove;
    @MockBean
    private EmployeeService employeeService;

    // ===== Security =====
    @MockBean
    private JwtService jwtService;
    @MockBean
    private MyUserDetailService myUserDetailService;
    @MockBean
    private JwtFilter jwtFilter;

    // =========================================================
    // POST /leaves/request
    // =========================================================
    @Nested
    class CreateLeaveRequestTests {

        @Test
        @WithMockUser(username = "emp@mail.com", roles = {"EMPLOYEE"})
        void shouldCreateLeaveRequest() throws Exception {

            CreateLeaveRequestDto dto = new CreateLeaveRequestDto();
            LeaveRequestDto response = new LeaveRequestDto();

            when(employeeService.getIdByEmail("emp@mail.com")).thenReturn(1L);
            when(service.createLeaveRequest(eq(1L), any()))
                    .thenReturn(response);

            mockMvc.perform(post("/leaves/request")
                            .principal(() -> "emp@mail.com")
                            .contentType(MediaType.APPLICATION_JSON)
                            .accept(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isOk());
        }
    }

    // =========================================================
    // GET /leaves/show
    // =========================================================
    @Nested
    class ShowAllLeavesTests {

        @Test
        @WithMockUser(username = "emp@mail.com")
        void shouldReturnAllLeaveRequests() throws Exception {

            when(employeeService.getIdByEmail("emp@mail.com")).thenReturn(1L);
            when(service.getAllLeaveRequest(1L))
                    .thenReturn(List.of(new LeaveRequestDto()));

            mockMvc.perform(get("/leaves/show")
                            .principal(() -> "emp@mail.com"))
                    .andExpect(status().isOk());
        }
    }

    // =========================================================
    // GET /leaves/cancel/{id}
    // =========================================================
    @Nested
    class CancelLeaveTests {

        @Test
        @WithMockUser(roles = {"EMPLOYEE"})
        void shouldCancelLeave() throws Exception {

            when(service.cancelLeave(1L))
                    .thenReturn(new LeaveRequestDto());

            mockMvc.perform(get("/leaves/cancel/1"))
                    .andExpect(status().isOk());
        }
    }

    // =========================================================
    // GET /leaves/pending
    // =========================================================
    @Nested
    class PendingLeavesTests {

        @Test
        @WithMockUser(roles = {"HOD"})
        void shouldReturnPendingLeaves() throws Exception {

            when(service.getAllPendingLeaves())
                    .thenReturn(List.of(new LeaveRequestDto()));

            mockMvc.perform(get("/leaves/pending"))
                    .andExpect(status().isOk());
        }
    }

    // =========================================================
    // GET /leaves/pending/hod
    // =========================================================
    @Nested
    class PendingHodLeavesTests {

        @Test
        @WithMockUser(roles = {"HOD"})
        void shouldReturnHodPendingLeaves() throws Exception {

            Authentication auth =
                    new TestingAuthenticationToken("hod@mail.com", null, "ROLE_HOD");

            when(service.getHodLeaveByDepartment(any()))
                    .thenReturn(List.of(new LeaveRequestDto()));

            mockMvc.perform(get("/leaves/pending/hod")
                            .principal(auth))
                    .andExpect(status().isOk());
        }
    }

    // =========================================================
    // POST /leaves/approve
    // =========================================================
    @Nested
    class ApproveLeaveTests {

        @Test
        @WithMockUser(roles = {"HOD"})
        void shouldApproveLeaveAsHod() throws Exception {

            CreateLeaveApprovalDto dto = new CreateLeaveApprovalDto();

            when(serviceApprove.approveLeaveByHOD(any(), any()))
                    .thenReturn(new LeaveApprovalDto());

            mockMvc.perform(post("/leaves/approve")
                            .contentType(MediaType.APPLICATION_JSON)
                            .accept(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isOk());
        }

        @Test
        @WithMockUser(roles = {"HR"})
        void shouldApproveLeaveAsHr() throws Exception {

            CreateLeaveApprovalDto dto = new CreateLeaveApprovalDto();

            when(serviceApprove.approveLeaveByHR(any(), any()))
                    .thenReturn(new LeaveApprovalDto());

            mockMvc.perform(post("/leaves/approve")
                            .contentType(MediaType.APPLICATION_JSON)
                            .accept(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isOk());
        }
    }

    // =========================================================
    // GET /leaves/report
    // =========================================================
    @Nested
    class MonthlyReportTests {

        @Test
        @WithMockUser(roles = {"ADMIN"})
        void shouldReturnMonthlyReport() throws Exception {

            when(serviceApprove.getMonthlyReport(1, 2026))
                    .thenReturn(List.of(new MonthlyLeaveReportDto()));

            mockMvc.perform(get("/leaves/report")
                            .param("month", "1")
                            .param("year", "2026"))
                    .andExpect(status().isOk());
        }
    }
}
