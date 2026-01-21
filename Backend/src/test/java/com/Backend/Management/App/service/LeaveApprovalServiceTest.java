package com.Backend.Management.App.service;

import com.Backend.Management.App.dto.CreateLeaveApprovalDto;
import com.Backend.Management.App.dto.LeaveApprovalDto;
import com.Backend.Management.App.dto.MonthlyLeaveReportDto;
import com.Backend.Management.App.exception.BadRequestException;
import com.Backend.Management.App.exception.LeaveRequestNotFoundException;
import com.Backend.Management.App.model.*;
import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.repository.LeaveApprovalRepository;
import com.Backend.Management.App.repository.LeaveRequestRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveApprovalServiceTest {

    @Mock
    private LeaveApprovalRepository approvalRepo;

    @Mock
    private LeaveRequestRepository leaveRequestRepo;

    @Mock
    private EmployeeRepository employeeRepo;

    @Mock
    private EmployeeLeaveBalanceService balanceService;

    @InjectMocks
    private LeaveApprovalService service;


    static class TestFactory {

        static Employee hod(String email, String dept) {
            Employee e = new Employee();
            e.setId(1L);
            e.setEmail(email);
            e.setDepartment(dept);
            e.setRole(Set.of(Role.HOD));
            return e;
        }

        static Employee hr(String email) {
            Employee e = new Employee();
            e.setId(2L);
            e.setEmail(email);
            e.setRole(Set.of(Role.HR));
            return e;
        }

        static Employee employee(String dept) {
            Employee e = new Employee();
            e.setId(3L);
            e.setDepartment(dept);
            return e;
        }

        static LeaveRequest hodPendingRequest() {
            LeaveRequest lr = new LeaveRequest();
            lr.setId(10L);
            lr.setEmployee(employee("IT"));
            lr.setFromDate(LocalDate.now().plusDays(1));
            lr.setToDate(LocalDate.now().plusDays(3));
            lr.setRequestedDays(3);
            lr.setStatus(LeaveStatus.HOD_PENDING);
            lr.setApprovals(new ArrayList<>());
            return lr;
        }

        static LeaveRequest hodApprovedRequest() {
            LeaveRequest lr = hodPendingRequest();
            lr.setStatus(LeaveStatus.HOD_APPROVED);

            LeaveApproval approval = new LeaveApproval();
            approval.setApprovedDays(3);
            approval.setApprovedFrom(lr.getFromDate());
            approval.setApprovedTo(lr.getToDate());
            approval.setResultingStatus(LeaveStatus.HOD_APPROVED);

            lr.addApproval(approval);
            return lr;
        }
    }

    @Nested
    @DisplayName("Approve Leave By HOD")
    class ApproveLeaveByHodTests {

        @Test
        void shouldApproveLeaveFully() {

            LeaveRequest request = TestFactory.hodPendingRequest();

            CreateLeaveApprovalDto dto = new CreateLeaveApprovalDto();
            dto.setLeaveRequestId(10L);
            dto.setApprovedFrom(request.getFromDate());
            dto.setApprovedTo(request.getToDate());
            dto.setRejected(false);

            Employee hod = TestFactory.hod("hod@company.com", "IT");

            Authentication auth = mock(Authentication.class);
            when(auth.getName()).thenReturn(hod.getEmail());

            when(leaveRequestRepo.findByLeaveRequestId(10L))
                    .thenReturn(request);
            when(employeeRepo.findByEmail(hod.getEmail()))
                    .thenReturn(Optional.of(hod));

            LeaveApprovalDto result =
                    service.approveLeaveByHOD(dto, auth);

            assertEquals(LeaveStatus.HOD_APPROVED, result.getResultingStatus());
            verify(approvalRepo).save(any());
            verify(leaveRequestRepo).save(request);
        }

        @Test
        void shouldRejectLeave() {

            LeaveRequest request = TestFactory.hodPendingRequest();

            CreateLeaveApprovalDto dto = new CreateLeaveApprovalDto();
            dto.setLeaveRequestId(10L);
            dto.setApprovedFrom(request.getFromDate());
            dto.setApprovedTo(request.getToDate());
            dto.setRejected(true);

            Employee hod = TestFactory.hod("hod@company.com", "IT");

            Authentication auth = mock(Authentication.class);
            when(auth.getName()).thenReturn(hod.getEmail());

            when(leaveRequestRepo.findByLeaveRequestId(10L))
                    .thenReturn(request);
            when(employeeRepo.findByEmail(hod.getEmail()))
                    .thenReturn(Optional.of(hod));

            LeaveApprovalDto result =
                    service.approveLeaveByHOD(dto, auth);

            assertEquals(LeaveStatus.HOD_REJECTED, result.getResultingStatus());
        }

        @Test
        void shouldFail_whenRequestNotFound() {
            CreateLeaveApprovalDto dto = new CreateLeaveApprovalDto();
            dto.setLeaveRequestId(99L);

            when(leaveRequestRepo.findByLeaveRequestId(99L))
                    .thenReturn(null);

            Authentication auth = mock(Authentication.class);

            assertThrows(LeaveRequestNotFoundException.class, () ->
                    service.approveLeaveByHOD(dto, auth));
        }

        @Test
        void shouldFail_whenHodFromDifferentDepartment() {

            LeaveRequest request = TestFactory.hodPendingRequest();
            Employee hod = TestFactory.hod("hod@company.com", "HR");

            Authentication auth = mock(Authentication.class);
            when(auth.getName()).thenReturn(hod.getEmail());

            when(leaveRequestRepo.findByLeaveRequestId(10L))
                    .thenReturn(request);
            when(employeeRepo.findByEmail(hod.getEmail()))
                    .thenReturn(Optional.of(hod));

            CreateLeaveApprovalDto dto = new CreateLeaveApprovalDto();
            dto.setLeaveRequestId(10L);
            dto.setApprovedFrom(request.getFromDate());
            dto.setApprovedTo(request.getToDate());

            assertThrows(BadRequestException.class, () ->
                    service.approveLeaveByHOD(dto, auth));
        }
    }

    @Nested
    @DisplayName("Approve Leave By HR")
    class ApproveLeaveByHrTests {

        @Test
        void shouldApproveLeaveAndDeductBalance() {

            LeaveRequest request = TestFactory.hodApprovedRequest();

            CreateLeaveApprovalDto dto = new CreateLeaveApprovalDto();
            dto.setLeaveRequestId(10L);
            dto.setRejected(false);

            Employee hr = TestFactory.hr("hr@company.com");

            Authentication auth = mock(Authentication.class);
            when(auth.getName()).thenReturn(hr.getEmail());

            when(leaveRequestRepo.findById(10L))
                    .thenReturn(Optional.of(request));
            when(employeeRepo.findByEmail(hr.getEmail()))
                    .thenReturn(Optional.of(hr));

            LeaveApprovalDto result =
                    service.approveLeaveByHR(dto, auth);

            assertEquals(LeaveStatus.APPROVED, result.getResultingStatus());
            verify(balanceService)
                    .processLeaveDeduction(any(), eq(request), anyInt());
        }

        @Test
        void shouldFail_whenRequestNotHodApproved() {

            LeaveRequest request = TestFactory.hodPendingRequest();

            CreateLeaveApprovalDto dto = new CreateLeaveApprovalDto();
            dto.setLeaveRequestId(10L);

            when(leaveRequestRepo.findById(10L)).thenReturn(Optional.of(request));

            Authentication auth = mock(Authentication.class);

            assertThrows(BadRequestException.class, () ->
                    service.approveLeaveByHR(dto, auth));
        }

        @Test
        void shouldFail_whenApproverNotHr() {

            LeaveRequest request = TestFactory.hodApprovedRequest();
            Employee hod = TestFactory.hod("hod@company.com", "IT");

            Authentication auth = mock(Authentication.class);
            when(auth.getName()).thenReturn(hod.getEmail());

            when(leaveRequestRepo.findById(10L))
                    .thenReturn(Optional.of(request));
            when(employeeRepo.findByEmail(hod.getEmail()))
                    .thenReturn(Optional.of(hod));

            CreateLeaveApprovalDto dto = new CreateLeaveApprovalDto();
            dto.setLeaveRequestId(10L);

            assertThrows(BadRequestException.class, () ->
                    service.approveLeaveByHR(dto, auth));
        }
    }

    @Nested
    @DisplayName("Get Monthly Report")
    class MonthlyReportTests {

        @Test
        void shouldReturnMonthlyReport() {

            when(approvalRepo.getMonthlyLeaveReport(1, 2026))
                    .thenReturn(List.of(new MonthlyLeaveReportDto()));

            List<MonthlyLeaveReportDto> result =
                    service.getMonthlyReport(1, 2026);

            assertEquals(1, result.size());
        }
    }
}
