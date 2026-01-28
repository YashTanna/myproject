package com.Backend.Management.App.controller;

import com.Backend.Management.App.configurer.SecurityConfig;
import com.Backend.Management.App.dto.EmployeeLeaveBalanceDto;
import com.Backend.Management.App.exception.GlobalExceptionHandler;
import com.Backend.Management.App.model.LeaveType;
import com.Backend.Management.App.service.EmployeeLeaveBalanceService;
import com.Backend.Management.App.service.EmployeeService;
import com.Backend.Management.App.service.JwtService;
import com.Backend.Management.App.service.MyUserDetailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeLeaveBalanceController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class EmployeeLeaveBalanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeLeaveBalanceService service;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private MyUserDetailService myUserDetailService;

    @Test
    @WithMockUser(username = "emp@mail.com", roles = {"EMPLOYEE"})
    void shouldReturnLeaveBalanceForLoggedInUser() throws Exception {

        EmployeeLeaveBalanceDto dto = new EmployeeLeaveBalanceDto();
        dto.setLeaveType(LeaveType.CASUAL);
        dto.setAllocatedDays(12);
        dto.setUsedDays(5);

        when(employeeService.getIdByEmail("emp@mail.com")).thenReturn(1L);
        when(service.getByEmployeeId(1L)).thenReturn(List.of(dto));

        mockMvc.perform(get("/leave-balance/show")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}