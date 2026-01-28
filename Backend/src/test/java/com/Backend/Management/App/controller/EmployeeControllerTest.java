package com.Backend.Management.App.controller;

import com.Backend.Management.App.configurer.SecurityConfig;
import com.Backend.Management.App.dto.*;
import com.Backend.Management.App.exception.GlobalExceptionHandler;
import com.Backend.Management.App.model.Gender;
import com.Backend.Management.App.model.Role;
import com.Backend.Management.App.service.EmployeeService;
import com.Backend.Management.App.service.JwtService;
import com.Backend.Management.App.service.MyUserDetailService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.projection.SpelAwareProxyProjectionFactory;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ===== Mocked Services =====
    @MockBean
    private EmployeeService service;

    @MockBean
    private BCryptPasswordEncoder encoder;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private MyUserDetailService myUserDetailService;


    // =========================================================
    // POST /employees/add
    // =========================================================
    @Nested
    class AddEmployeeTests {

        @Test
        @WithMockUser(roles = {"ADMIN"})
        void shouldAddEmployeeSuccessfully() throws Exception {

            EmployeeDto dto = new EmployeeDto();
            dto.setFirstName("John");
            dto.setLastName("Doe");
            dto.setEmail("test@mail.com");
            dto.setPasswordHash("plainPassword");
            dto.setDepartment("IT");
            dto.setDesignation("Developer");
            dto.setEmployeeCode("EMP001");
            dto.setGender(Gender.MALE);
            dto.setBaseSalary(50000.0);
            dto.setRole(Set.of(Role.EMPLOYEE));

            dto.setDateOfBirth(LocalDate.of(1995, 5, 10));

            AddressDto address = new AddressDto();
            address.setStreet("Street");
            address.setCity("City");
            address.setState("State");
            address.setPincode("123456");
            address.setCountry("India");
            dto.setAddress(address);

            when(encoder.encode(anyString())).thenReturn("encoded");
            when(service.createEmployee(any())).thenReturn(dto);

            mockMvc.perform(post("/employees/add")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isOk());
        }
    }


    // =========================================================
    // GET /employees/{id}
    // =========================================================
    @Nested
    class GetEmployeeByIdTests {
        @Test
        @WithMockUser(roles = {"HR"})
        void shouldReturnEmployee() throws Exception {
            when(service.findEmployeeById(1L)).thenReturn(new EmployeeDto());

            mockMvc.perform(get("/employees/1"))
                    .andDo(print())
                    .andExpect(status().isOk());
        }
    }

    // =========================================================
    // DELETE /employees/{id}
    // =========================================================
    @Nested
    class DeleteEmployeeTests {
        @Test
        @WithMockUser(roles = {"HR"})
        void shouldDeleteEmployee() throws Exception {
            when(service.deleteEmployee(1L)).thenReturn(new EmployeeDto());

            mockMvc.perform(delete("/employees/1")
                            .with(csrf()))
                    .andDo(print())
                    .andExpect(status().isOk());
        }
    }

    // =========================================================
    // GET /employees/profile
    // =========================================================
    @Nested
    class ShowOwnProfileTests {
        @Test
        @WithMockUser(username = "user@mail.com", roles = {"EMPLOYEE"})
        void shouldReturnOwnProfile() throws Exception {
            when(service.findEmployeeByEmail("user@mail.com"))
                    .thenReturn(new EmployeeDto());

            mockMvc.perform(get("/employees/profile"))
                    .andDo(print())
                    .andExpect(status().isOk());
        }
    }

    // =========================================================
    // PATCH /employees/change-password
    // =========================================================
    @Nested
    class ChangePasswordTests {

        @Test
        @WithMockUser(username = "user@mail.com", roles = {"EMPLOYEE"})
        void shouldChangePasswordSuccessfully() throws Exception {

            ChangePasswordDto dto = new ChangePasswordDto();
            dto.setCurrentPassword("oldPassword");
            dto.setNewPassword("newPassword123"); // ✅ valid length

            when(service.getIdByEmail("user@mail.com")).thenReturn(1L);
            doNothing().when(service)
                    .updatePassword(eq(1L), any(ChangePasswordDto.class));

            mockMvc.perform(patch("/employees/change-password")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("Password changed Successfully"));
        }
    }


    // =========================================================
    // GET /employees/subordinators
    // =========================================================
    @Nested
    class GetSubordinatorsTests {
        @Test
        @WithMockUser(username = "hod@mail.com", roles = {"HOD"})
        void shouldReturnSubordinates() throws Exception {
            when(service.getIdByEmail("hod@mail.com")).thenReturn(1L);
            when(service.getAllSubordinators(1L))
                    .thenReturn(List.of(new SubordinateDto()));

            mockMvc.perform(get("/employees/subordinators"))
                    .andDo(print())
                    .andExpect(status().isOk());
        }
    }

    // =========================================================
    // PATCH /employees/me/profile
    // =========================================================
    @Nested
    class UpdateOwnProfileTests {
        @Test
        @WithMockUser(username = "emp@mail.com", roles = {"EMPLOYEE"})
        void shouldUpdateProfile() throws Exception {
            UpdateMyProfile dto = new UpdateMyProfile();

            when(service.getIdByEmail("emp@mail.com")).thenReturn(1L);
            when(service.updateMyProfile(eq(1L), any()))
                    .thenReturn(new EmployeeDto());

            mockMvc.perform(patch("/employees/me/profile")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dto)))
                    .andDo(print())
                    .andExpect(status().isOk());
        }
    }

    // =========================================================
    // GET /employees
    // =========================================================


    @Nested
    class GetAllEmployeesTests {

        @Test
        @WithMockUser(roles = {"ADMIN"})
        void shouldReturnEmployeeList() throws Exception {

            SpelAwareProxyProjectionFactory factory =
                    new SpelAwareProxyProjectionFactory();

            Map<String, Object> source = new HashMap<>();
            source.put("id", 1L);
            source.put("firstName", "John");
            source.put("lastName", "Doe");
            source.put("email", "john@mail.com");
            source.put("employeeCode", "EMP001");
            source.put("department", "IT");
            source.put("designation", "Developer");
            source.put("role", Set.of(Role.EMPLOYEE));
            source.put("active", true);

            EmployeeMinimalView projection =
                    factory.createProjection(EmployeeMinimalView.class, source);

            when(service.getAllMinimal())
                    .thenReturn(List.of(projection));

            mockMvc.perform(get("/employees"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$[0].email").value("john@mail.com"))
                    .andExpect(jsonPath("$[0].employeeCode").value("EMP001"))
                    .andExpect(jsonPath("$[0].active").value(true));
        }
    }

}