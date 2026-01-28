package com.Backend.Management.App.service;

import com.Backend.Management.App.dto.CreateLeaveApprovalDto;
import com.Backend.Management.App.dto.LeaveApprovalDto;
import com.Backend.Management.App.dto.MonthlyLeaveReportDto;
import com.Backend.Management.App.exception.BadRequestException;
import com.Backend.Management.App.model.*;
import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.repository.LeaveApprovalRepository;
import com.Backend.Management.App.repository.LeaveRequestRepository;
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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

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

    // ---------- FACTORY ----------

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
            lr.setRequestedDays(3.0);
            lr.setLeaveDuration(LeaveDuration.FULL);
            lr.setStatus(LeaveStatus.HOD_PENDING);
            lr.setApprovals(new ArrayList<>());
            return lr;
        }

        static LeaveRequest hodApprovedRequest() {
            LeaveRequest lr = hodPendingRequest();
            lr.setStatus(LeaveStatus.HOD_APPROVED);

            LeaveApproval approval = new LeaveApproval();
            approval.setApprovedDays(3.0);
            approval.setApprovedFrom(lr.getFromDate());
            approval.setApprovedTo(lr.getToDate());
            approval.setResultingStatus(LeaveStatus.HOD_APPROVED);

            lr.addApproval(approval);
            return lr;
        }
    }

    // =======================
    // HOD TESTS
    // =======================

    @Nested
    class ApproveLeaveByHodTests {

        @Test
        void shouldApproveLeaveFully() {

            LeaveRequest request = TestFactory.hodPendingRequest();

            CreateLeaveApprovalDto dto = new CreateLeaveApprovalDto();
            dto.setLeaveRequestId(10L);
            dto.setApprovedFrom(request.getFromDate());
            dto.setApprovedTo(request.getToDate());

            Employee hod = TestFactory.hod("hod@company.com", "IT");

            Authentication auth = mock(Authentication.class);
            when(auth.getName()).thenReturn(hod.getEmail());

            when(leaveRequestRepo.findByLeaveRequestId(10L)).thenReturn(request);
            when(employeeRepo.findByEmail(hod.getEmail())).thenReturn(Optional.of(hod));

            LeaveApprovalDto result = service.approveLeaveByHOD(dto, auth);

            assertEquals(LeaveStatus.HOD_APPROVED, result.getResultingStatus());
        }

        @Test
        void shouldApproveHalfDayLeave() {

            LeaveRequest request = TestFactory.hodPendingRequest();
            request.setLeaveDuration(LeaveDuration.HALF);
            request.setRequestedDays(0.5);

            CreateLeaveApprovalDto dto = new CreateLeaveApprovalDto();
            dto.setLeaveRequestId(10L);
            dto.setApprovedFrom(request.getFromDate());
            dto.setApprovedTo(request.getFromDate());

            Employee hod = TestFactory.hod("hod@company.com", "IT");

            Authentication auth = mock(Authentication.class);
            when(auth.getName()).thenReturn(hod.getEmail());

            when(leaveRequestRepo.findByLeaveRequestId(10L)).thenReturn(request);
            when(employeeRepo.findByEmail(hod.getEmail())).thenReturn(Optional.of(hod));

            LeaveApprovalDto result = service.approveLeaveByHOD(dto, auth);

            assertEquals(LeaveStatus.HOD_APPROVED, result.getResultingStatus());
        }

        @Test
        void shouldFail_whenHalfDayApprovedForMultipleDates() {

            LeaveRequest request = TestFactory.hodPendingRequest();
            request.setLeaveDuration(LeaveDuration.HALF);

            CreateLeaveApprovalDto dto = new CreateLeaveApprovalDto();
            dto.setLeaveRequestId(10L);
            dto.setApprovedFrom(request.getFromDate());
            dto.setApprovedTo(request.getFromDate().plusDays(1));

            Employee hod = TestFactory.hod("hod@company.com", "IT");

            Authentication auth = mock(Authentication.class);

            when(leaveRequestRepo.findByLeaveRequestId(10L)).thenReturn(request);

            assertThrows(BadRequestException.class,
                    () -> service.approveLeaveByHOD(dto, auth));
        }
    }

    // =======================
    // HR TESTS
    // =======================

    @Nested
    class ApproveLeaveByHrTests {

        @Test
        void shouldFail_whenHalfDayApprovalIsInvalid() {

            LeaveRequest request = TestFactory.hodApprovedRequest();
            request.setLeaveDuration(LeaveDuration.HALF);
            request.getApprovals().get(0).setApprovedDays(1.0);

            CreateLeaveApprovalDto dto = new CreateLeaveApprovalDto();
            dto.setLeaveRequestId(10L);

            Employee hr = TestFactory.hr("hr@company.com");

            Authentication auth = mock(Authentication.class);
            when(auth.getName()).thenReturn(hr.getEmail());

            when(leaveRequestRepo.findById(10L)).thenReturn(Optional.of(request));
            when(employeeRepo.findByEmail(hr.getEmail())).thenReturn(Optional.of(hr));

            assertThrows(BadRequestException.class,
                    () -> service.approveLeaveByHR(dto, auth));
        }
    }

    // =======================
    // REPORT
    // =======================

    @Nested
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
