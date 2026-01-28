package com.Backend.Management.App.integration.service;

import com.Backend.Management.App.dto.CreateLeaveApprovalDto;
import com.Backend.Management.App.integration.config.BaseIntegrationTest;
import com.Backend.Management.App.model.*;
import com.Backend.Management.App.repository.EmployeeLeaveBalanceRepository;
import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.repository.LeaveRequestRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
class LeaveApprovalServiceIT extends BaseIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    EmployeeRepository employeeRepository;

    @Autowired
    LeaveRequestRepository leaveRequestRepository;

    @Autowired
    EmployeeLeaveBalanceRepository balanceRepository;

    @Autowired
    ObjectMapper objectMapper;

    Employee employee;
    Employee hod;
    Employee hr;

    @BeforeEach
    void setup() {
        balanceRepository.deleteAll();
        leaveRequestRepository.deleteAll();
        employeeRepository.deleteAll();

        String runId = UUID.randomUUID().toString();

        hod = createEmployee("hod_" + runId + "@company.com", Set.of(Role.HOD), "IT");
        hr = createEmployee("hr_" + runId + "@company.com", Set.of(Role.HR), "HR");
        employee = createEmployee("emp_" + runId + "@company.com", Set.of(Role.EMPLOYEE), "IT");

        employee.setManager(hod);
        employeeRepository.save(employee);

        EmployeeLeaveBalance balance = new EmployeeLeaveBalance();
        balance.setEmployee(employee);
        balance.setLeaveType(LeaveType.CASUAL);
        balance.setYear(LocalDate.now().getYear());
        balance.setAllocatedDays(10);
        balance.setUsedDays(0);
        balanceRepository.save(balance);
    }

    private void authenticate(String email, Role role) {
        // 1. Completely wipe the previous session
        SecurityContextHolder.clearContext();

        // 2. Create the new persona
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                email,
                null,
                Set.of(new SimpleGrantedAuthority("ROLE_" + role.name()))
        );

        // 3. Apply it to the current thread
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private LeaveRequest createPendingLeave() {
        LeaveRequest lr = new LeaveRequest();
        lr.setEmployee(employee);
        lr.setLeaveType(LeaveType.CASUAL);
        lr.setFromDate(LocalDate.now().plusDays(1));
        lr.setToDate(LocalDate.now().plusDays(3));
        lr.setRequestedDays(3);
        lr.setLeaveDuration(LeaveDuration.FULL);
        lr.setStatus(LeaveStatus.HOD_PENDING);
        lr.setApprovals(new ArrayList<>());
        return leaveRequestRepository.save(lr);
    }

    // UPDATED HELPER: Added approverId
    private CreateLeaveApprovalDto hodDto(LeaveRequest lr, boolean rejected) {
        CreateLeaveApprovalDto dto = new CreateLeaveApprovalDto();
        dto.setLeaveRequestId(lr.getId());
        dto.setApproverId(hod.getId());
        dto.setApprovedFrom(lr.getFromDate());
        dto.setApprovedTo(lr.getToDate());
        dto.setRejected(rejected);
        dto.setComment(rejected ? "Rejected" : "Approved");
        return dto;
    }

    private CreateLeaveApprovalDto hrDto(LeaveRequest lr, boolean rejected) {
        CreateLeaveApprovalDto dto = new CreateLeaveApprovalDto();
        dto.setLeaveRequestId(lr.getId());
        dto.setApproverId(hr.getId());
        // Add these two lines!
        dto.setApprovedFrom(lr.getFromDate());
        dto.setApprovedTo(lr.getToDate());

        dto.setRejected(rejected);
        dto.setComment(rejected ? "Rejected by HR" : "Approved by HR");
        return dto;
    }

    private void perform(String url, CreateLeaveApprovalDto dto,
                         org.springframework.test.web.servlet.ResultMatcher expected)
            throws Exception {
        mockMvc.perform(
                        post(url)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto))
                )
                .andExpect(expected);
    }

    private Employee createEmployee(String email, Set<Role> roles, String dept) {
        Address address = new Address();
        address.setStreet("Street");
        address.setCity("City");
        address.setState("State");
        address.setCountry("India");
        address.setPincode("123456");

        Employee e = new Employee();
        e.setFirstName("Test");
        e.setLastName("User");
        e.setEmail(email);
        e.setPhone(UUID.randomUUID().toString());
        e.setEmployeeCode(UUID.randomUUID().toString());
        e.setDepartment(dept);
        e.setDesignation("Engineer");
        e.setDateOfBirth(LocalDate.of(1998, 1, 1));
        e.setDateOfJoining(LocalDate.of(2024, 1, 1));
        e.setPasswordHash("password");
        e.setBaseSalary(50000);
        e.setActive(true);

        // FIX: Wrap the immutable Set.of() in a mutable HashSet
        // This prevents the UnsupportedOperationException during hibernate merge/save
        e.setRole(new HashSet<>(roles));

        e.setAddress(address);

        return employeeRepository.save(e);
    }


    // Add this method at the bottom of your class
    private String asJsonString(final Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Nested
    @DisplayName("approveLeaveByHOD")
    class ApproveLeaveByHOD {

        @Test
        void shouldApproveLeave() throws Exception {
            LeaveRequest lr = createPendingLeave();
            authenticate(hod.getEmail(), Role.HOD);
            perform("/leaves/approve-hod", hodDto(lr, false), status().isOk());
            assertEquals(LeaveStatus.HOD_APPROVED,
                    leaveRequestRepository.findById(lr.getId()).orElseThrow().getStatus());
        }

        @Test
        void shouldPartiallyApproveLeave() throws Exception {
            LeaveRequest lr = createPendingLeave();
            authenticate(hod.getEmail(), Role.HOD);
            CreateLeaveApprovalDto dto = hodDto(lr, false);
            dto.setApprovedTo(lr.getFromDate().plusDays(1));
            perform("/leaves/approve-hod", dto, status().isOk());
            assertEquals(LeaveStatus.HOD_PARTIALLY_APPROVED,
                    leaveRequestRepository.findById(lr.getId()).orElseThrow().getStatus());
        }

        @Test
        void shouldRejectLeave() throws Exception {
            LeaveRequest lr = createPendingLeave();
            authenticate(hod.getEmail(), Role.HOD);
            perform("/leaves/approve-hod", hodDto(lr, true), status().isOk());
            assertEquals(LeaveStatus.HOD_REJECTED,
                    leaveRequestRepository.findById(lr.getId()).orElseThrow().getStatus());
        }

        @Test
        void employeeCannotApprove() throws Exception {
            LeaveRequest lr = createPendingLeave();
            authenticate(employee.getEmail(), Role.EMPLOYEE);
            // Now that approverId is present, this will bypass Validation and hit Security (403)
            perform("/leaves/approve-hod", hodDto(lr, false), status().isForbidden());
        }

        @Test
        void hodFromDifferentDepartmentFails() throws Exception {
            LeaveRequest lr = createPendingLeave();
            Employee otherHod = createEmployee("hod_other@" + UUID.randomUUID(), Set.of(Role.HOD), "HR");
            authenticate(otherHod.getEmail(), Role.HOD);

            CreateLeaveApprovalDto dto = hodDto(lr, false);
            dto.setApproverId(otherHod.getId()); // Match the authenticated user

            perform("/leaves/approve-hod", dto, status().isBadRequest());
        }

        @Test
        void invalidStatusFails() throws Exception {
            LeaveRequest lr = createPendingLeave();
            lr.setStatus(LeaveStatus.APPROVED);
            leaveRequestRepository.save(lr);
            authenticate(hod.getEmail(), Role.HOD);
            perform("/leaves/approve-hod", hodDto(lr, false), status().isBadRequest());
        }

        @Test
        void invalidApprovedDateFails() throws Exception {
            LeaveRequest lr = createPendingLeave();
            authenticate(hod.getEmail(), Role.HOD);
            CreateLeaveApprovalDto dto = hodDto(lr, false);
            dto.setApprovedFrom(lr.getFromDate().minusDays(1));
            perform("/leaves/approve-hod", dto, status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("approveLeaveByHR")
    class ApproveLeaveByHR {

        @Test
        void hrApprovesAfterHod() throws Exception {
            LeaveRequest lr = createPendingLeave();

            // 1. HOD Approves using 'user()' post-processor
            mockMvc.perform(post("/leaves/approve-hod")
                            .with(user(hod.getEmail()).roles("HOD")) // Force HOD here
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(asJsonString(hodDto(lr, false))))
                    .andExpect(status().isOk());

            // 2. HR Approves using 'user()' post-processor
            mockMvc.perform(post("/leaves/approve-hr")
                            .with(user(hr.getEmail()).roles("HR"))  // Force HR here
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(asJsonString(hrDto(lr, false))))
                    .andExpect(status().isOk());

            // 3. Verify
            assertEquals(LeaveStatus.APPROVED,
                    leaveRequestRepository.findById(lr.getId()).get().getStatus());
        }

        @Test
        @Transactional
        void hrRejectsLeave() throws Exception {
            LeaveRequest lr = createPendingLeave();

            // STEP 1: HOD Approves (Creating the necessary HOD_APPROVED state)
            mockMvc.perform(post("/leaves/approve-hod")
                            .with(user(hod.getEmail()).roles("HOD"))
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(asJsonString(hodDto(lr, false)))) // rejected = false
                    .andExpect(status().isOk());

            // STEP 2: HR Rejects
            // Note: hrDto(lr, true) sets 'rejected: true' in the payload
            mockMvc.perform(post("/leaves/approve-hr")
                            .with(user(hr.getEmail()).roles("HR"))
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(asJsonString(hrDto(lr, true)))) // rejected = true
                    .andExpect(status().isOk());

            // STEP 3: Verify final database state
            LeaveRequest updatedLr = leaveRequestRepository.findById(lr.getId()).orElseThrow();
            assertEquals(LeaveStatus.REJECTED, updatedLr.getStatus());

            // Optional: Verify the last approval record is also marked REJECTED
            LeaveApproval lastApproval = updatedLr.getApprovals().get(updatedLr.getApprovals().size() - 1);
            assertEquals(LeaveStatus.REJECTED, lastApproval.getResultingStatus());
        }

        @Test
        void hrCannotApproveWithoutHod() throws Exception {
            LeaveRequest lr = createPendingLeave();
            authenticate(hr.getEmail(), Role.HR);
            perform("/leaves/approve-hr", hrDto(lr, false), status().isBadRequest());
        }

        @Test
        void nonHrCannotApprove() throws Exception {
            LeaveRequest lr = createPendingLeave();
            authenticate(employee.getEmail(), Role.EMPLOYEE);
            perform("/leaves/approve-hr", hrDto(lr, false), status().isForbidden());
        }

        @Test
        void hrHandlesPartialApproval() throws Exception {
            LeaveRequest lr = createPendingLeave();

            // HOD partially approves
            CreateLeaveApprovalDto hDto = hodDto(lr, false);
            LocalDate shortenedDate = lr.getFromDate().plusDays(1);
            hDto.setApprovedTo(shortenedDate);

            mockMvc.perform(post("/leaves/approve-hod")
                            .with(user(hod.getEmail()).roles("HOD"))
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(asJsonString(hDto)))
                    .andExpect(status().isOk());

            // HR approves
            CreateLeaveApprovalDto hrDto = hrDto(lr, false);
            hrDto.setApprovedTo(shortenedDate);

            mockMvc.perform(post("/leaves/approve-hr")
                            .with(user(hr.getEmail()).roles("HR"))
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(asJsonString(hrDto)))
                    .andExpect(status().isOk());

            LeaveRequest updatedLr =
                    leaveRequestRepository.findById(lr.getId()).orElseThrow();

            assertEquals(LeaveStatus.PARTIALLY_APPROVED, updatedLr.getStatus());
            assertEquals(2.0, updatedLr.getApprovedDays());
        }
    }
}