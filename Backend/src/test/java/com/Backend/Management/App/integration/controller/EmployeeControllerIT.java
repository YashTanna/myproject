package com.Backend.Management.App.integration.controller;

import com.Backend.Management.App.dto.ChangePasswordDto;
import com.Backend.Management.App.dto.UpdateMyProfile;
import com.Backend.Management.App.integration.config.BaseIntegrationTest;
import com.Backend.Management.App.model.Address;
import com.Backend.Management.App.model.Employee;
import com.Backend.Management.App.model.Role;
import com.Backend.Management.App.repository.EmployeeRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EmployeeControllerIT extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private BCryptPasswordEncoder encoder;

    private Employee employee;

    @BeforeEach
    void setUp() {
        Employee emp = new Employee();
        emp.setFirstName("Test");
        emp.setLastName("Employee");
        emp.setEmail("employee@test.com");
        emp.setPhone("9999999999");
        emp.setDepartment("IT");
        emp.setDesignation("Developer");
        emp.setEmployeeCode("EMP001");
        emp.setPasswordHash(encoder.encode("password123"));
        emp.setDateOfJoining(LocalDate.now().minusYears(1));
        emp.setDateOfBirth(LocalDate.of(1998, 1, 1));
        emp.setBaseSalary(50000);
        emp.setActive(true);
        emp.getRole().add(Role.EMPLOYEE);

        Address address = new Address();
        address.setStreet("Street");
        address.setCity("City");
        address.setState("State");
        address.setCountry("India");
        address.setPincode("123456");

        emp.setAddress(address);

        employee = employeeRepository.saveAndFlush(emp);
    }

    // =====================================================
    // PROFILE ENDPOINT
    // =====================================================

    @Nested
    @DisplayName("GET /employees/profile")
    class ProfileTests {

        @Test
        @WithMockUser(username = "employee@test.com", roles = "EMPLOYEE")
        void employeeCanViewOwnProfile() throws Exception {
            mockMvc.perform(get("/employees/profile"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.email").value("employee@test.com"))
                    .andExpect(jsonPath("$.firstName").value("Test"));
        }

        @Test
        void unauthenticatedUserIsRejected() throws Exception {
            mockMvc.perform(get("/employees/profile"))
                    .andExpect(status().isForbidden());
        }
    }

    // =====================================================
    // CHANGE PASSWORD ENDPOINT
    // =====================================================

    @Nested
    @DisplayName("PATCH /employees/change-password")
    class ChangePasswordTests {

        @Test
        @WithMockUser(username = "employee@test.com", roles = "EMPLOYEE")
        void passwordChangedSuccessfully() throws Exception {

            ChangePasswordDto dto = new ChangePasswordDto();
            dto.setCurrentPassword("password123");
            dto.setNewPassword("newPassword123");

            mockMvc.perform(
                            patch("/employees/change-password")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(dto))
                    )
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("Password changed Successfully"));
        }

        @Test
        @WithMockUser(username = "employee@test.com", roles = "EMPLOYEE")
        void wrongCurrentPasswordRejected() throws Exception {

            ChangePasswordDto dto = new ChangePasswordDto();
            dto.setCurrentPassword("wrongPassword");
            dto.setNewPassword("newPassword123");

            mockMvc.perform(
                            patch("/employees/change-password")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(dto))
                    )
                    .andExpect(status().isBadRequest());
        }
    }

    // =====================================================
    // UPDATE OWN PROFILE ENDPOINT
    // =====================================================

    @Nested
    @DisplayName("PATCH /employees/me/profile")
    class UpdateProfileTests {

        @Test
        @WithMockUser(username = "employee@test.com", roles = "EMPLOYEE")
        void employeeCanUpdateOwnProfile() throws Exception {

            UpdateMyProfile dto = new UpdateMyProfile();
            dto.setPhone("8888888888");

            mockMvc.perform(
                            patch("/employees/me/profile")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(dto))
                    )
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.phone").value("8888888888"));
        }
    }

    // =====================================================
    // AUTHORIZATION TESTS
    // =====================================================

    @Nested
    @DisplayName("Authorization rules")
    class AuthorizationTests {

        @Test
        @WithMockUser(username = "employee@test.com", roles = "EMPLOYEE")
        void employeeCannotAccessAdminEndpoint() throws Exception {
            mockMvc.perform(get("/employees/manager"))
                    .andExpect(status().isForbidden());
        }
    }
}
