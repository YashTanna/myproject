package com.Backend.Management.App.service;

import com.Backend.Management.App.dto.CreateLeaveRequestDto;
import com.Backend.Management.App.dto.LeaveRequestDto;
import com.Backend.Management.App.exception.BusinessException;
import com.Backend.Management.App.model.*;
import com.Backend.Management.App.repository.EmployeeLeaveBalanceRepository;
import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.repository.LeaveRequestRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeaveRequestServiceTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeLeaveBalanceRepository balanceRepository;

    @InjectMocks
    private LeaveRequestService leaveRequestService;

    @Nested
    @DisplayName("Create Leave Request")
    class CreateLeave {

        // ---------- SUCCESS CASES ----------

        @Test
        void shouldCreateFullDayLeaveSuccessfully() {
            Long empId = 1L;

            CreateLeaveRequestDto dto = new CreateLeaveRequestDto();
            dto.setFromDate(LocalDate.now().plusDays(1));
            dto.setToDate(LocalDate.now().plusDays(3));
            dto.setLeaveType(LeaveType.CASUAL);
            dto.setLeaveDuration(LeaveDuration.FULL);
            dto.setReason("Vacation");

            Employee employee = new Employee();
            employee.setId(empId);

            EmployeeLeaveBalance balance = new EmployeeLeaveBalance();
            balance.setAllocatedDays(10);
            balance.setUsedDays(0);

            when(leaveRequestRepository.findOverlappingLeaves(anyLong(), any(), any()))
                    .thenReturn(List.of());

            when(balanceRepository.findByLeaveTypeAndEmployeeIdAndYear(
                    eq(LeaveType.CASUAL), eq(empId), anyInt()))
                    .thenReturn(Optional.of(balance));

            when(employeeRepository.findById(empId))
                    .thenReturn(Optional.of(employee));

            when(leaveRequestRepository.save(any(LeaveRequest.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            LeaveRequestDto result =
                    leaveRequestService.createLeaveRequest(empId, dto);

            assertNotNull(result);
            verify(leaveRequestRepository).save(any(LeaveRequest.class));
        }

        @Test
        void shouldCreateHalfDayLeaveSuccessfully() {
            Long empId = 1L;

            CreateLeaveRequestDto dto = new CreateLeaveRequestDto();
            dto.setFromDate(LocalDate.now().plusDays(1));
            dto.setToDate(LocalDate.now().plusDays(1));
            dto.setLeaveType(LeaveType.CASUAL);
            dto.setLeaveDuration(LeaveDuration.HALF);
            dto.setReason("Personal");

            Employee employee = new Employee();
            employee.setId(empId);

            EmployeeLeaveBalance balance = new EmployeeLeaveBalance();
            balance.setUsedDays(1.0);
            balance.setAllocatedDays(2.0);

            when(leaveRequestRepository.findOverlappingLeaves(anyLong(), any(), any()))
                    .thenReturn(List.of());

            when(balanceRepository.findByLeaveTypeAndEmployeeIdAndYear(
                    eq(LeaveType.CASUAL), eq(empId), anyInt()))
                    .thenReturn(Optional.of(balance));

            when(employeeRepository.findById(empId))
                    .thenReturn(Optional.of(employee));

            when(leaveRequestRepository.save(any(LeaveRequest.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            LeaveRequestDto result =
                    leaveRequestService.createLeaveRequest(empId, dto);

            assertNotNull(result);
            verify(leaveRequestRepository).save(any(LeaveRequest.class));
        }

        // ---------- VALIDATION FAILURES ----------

        @Test
        void shouldThrowException_whenDatesAreNull() {
            CreateLeaveRequestDto dto = new CreateLeaveRequestDto();
            dto.setLeaveDuration(LeaveDuration.FULL);

            assertThrows(BusinessException.class, () ->
                    leaveRequestService.createLeaveRequest(1L, dto));
        }

        @Test
        void shouldThrowException_whenLeaveDurationMissing() {
            CreateLeaveRequestDto dto = new CreateLeaveRequestDto();
            dto.setFromDate(LocalDate.now().plusDays(1));
            dto.setToDate(LocalDate.now().plusDays(1));
            dto.setLeaveType(LeaveType.CASUAL);

            assertThrows(BusinessException.class, () ->
                    leaveRequestService.createLeaveRequest(1L, dto));
        }

        @Test
        void shouldThrowException_whenFromDateAfterToDate_forFullDay() {
            CreateLeaveRequestDto dto = new CreateLeaveRequestDto();
            dto.setFromDate(LocalDate.now().plusDays(5));
            dto.setToDate(LocalDate.now().plusDays(1));
            dto.setLeaveType(LeaveType.CASUAL);
            dto.setLeaveDuration(LeaveDuration.FULL);

            assertThrows(BusinessException.class, () ->
                    leaveRequestService.createLeaveRequest(1L, dto));
        }

        @Test
        void shouldThrowException_whenLeaveInPast() {
            CreateLeaveRequestDto dto = new CreateLeaveRequestDto();
            dto.setFromDate(LocalDate.now().minusDays(1));
            dto.setToDate(LocalDate.now().plusDays(1));
            dto.setLeaveType(LeaveType.CASUAL);
            dto.setLeaveDuration(LeaveDuration.FULL);

            assertThrows(BusinessException.class, () ->
                    leaveRequestService.createLeaveRequest(1L, dto));
        }

        @Test
        void shouldThrowException_whenOverlappingLeaveExists() {
            CreateLeaveRequestDto dto = new CreateLeaveRequestDto();
            dto.setFromDate(LocalDate.now().plusDays(1));
            dto.setToDate(LocalDate.now().plusDays(2));
            dto.setLeaveType(LeaveType.CASUAL);
            dto.setLeaveDuration(LeaveDuration.FULL);

            when(leaveRequestRepository.findOverlappingLeaves(anyLong(), any(), any()))
                    .thenReturn(List.of(new LeaveRequest()));

            assertThrows(BusinessException.class, () ->
                    leaveRequestService.createLeaveRequest(1L, dto));
        }

        @Test
        void shouldThrowException_whenBalanceInsufficient_forFullDay() {
            CreateLeaveRequestDto dto = new CreateLeaveRequestDto();
            dto.setFromDate(LocalDate.now().plusDays(1));
            dto.setToDate(LocalDate.now().plusDays(3));
            dto.setLeaveType(LeaveType.CASUAL);
            dto.setLeaveDuration(LeaveDuration.FULL);

            EmployeeLeaveBalance balance = new EmployeeLeaveBalance();
            balance.setAllocatedDays(10);
            balance.setUsedDays(1);

            when(leaveRequestRepository.findOverlappingLeaves(anyLong(), any(), any()))
                    .thenReturn(List.of());

            when(balanceRepository.findByLeaveTypeAndEmployeeIdAndYear(any(), anyLong(), anyInt()))
                    .thenReturn(Optional.of(balance));

            assertThrows(BusinessException.class, () ->
                    leaveRequestService.createLeaveRequest(1L, dto));
        }

        @Test
        void shouldThrowException_whenBalanceInsufficient_forHalfDay() {
            CreateLeaveRequestDto dto = new CreateLeaveRequestDto();
            dto.setFromDate(LocalDate.now().plusDays(1));
            dto.setToDate(LocalDate.now().plusDays(1));
            dto.setLeaveType(LeaveType.CASUAL);
            dto.setLeaveDuration(LeaveDuration.HALF);

            EmployeeLeaveBalance balance = new EmployeeLeaveBalance();
            balance.setAllocatedDays(10);
            balance.setUsedDays(10);

            when(leaveRequestRepository.findOverlappingLeaves(anyLong(), any(), any()))
                    .thenReturn(List.of());

            when(balanceRepository.findByLeaveTypeAndEmployeeIdAndYear(any(), anyLong(), anyInt()))
                    .thenReturn(Optional.of(balance));

            assertThrows(BusinessException.class, () ->
                    leaveRequestService.createLeaveRequest(1L, dto));
        }

        @Test
        void shouldThrowException_whenHalfDayWithMultipleDays() {
            CreateLeaveRequestDto dto = new CreateLeaveRequestDto();
            dto.setFromDate(LocalDate.now().plusDays(1));
            dto.setToDate(LocalDate.now().plusDays(2));
            dto.setLeaveType(LeaveType.CASUAL);
            dto.setLeaveDuration(LeaveDuration.HALF);

            assertThrows(BusinessException.class, () ->
                    leaveRequestService.createLeaveRequest(1L, dto));
        }
    }


    @Nested
    @DisplayName("Cancel Leave Request")
    class CancelLeave {
        @Test
        void shouldCancelLeave_whenFutureLeaveAndNoApprovals() {
            LeaveRequest request = new LeaveRequest();
            request.setId(1L);
            request.setFromDate(LocalDate.now().plusDays(2));
            request.setStatus(LeaveStatus.HOD_PENDING);
            request.setApprovals(new ArrayList<>());
            Employee emp = new Employee();
            emp.setId(1L);
            request.setEmployee(emp);

            when(leaveRequestRepository.findById(1L))
                    .thenReturn(Optional.of(request));

            when(leaveRequestRepository.save(any()))
                    .thenReturn(request);

            LeaveRequestDto dto = leaveRequestService.cancelLeave(1L);

            assertEquals(LeaveStatus.CANCELLED, dto.getStatus());
        }

        @Test
        void shouldThrowException_whenCancellingPastLeave() {
            LeaveRequest request = new LeaveRequest();
            request.setFromDate(LocalDate.now().minusDays(1));

            when(leaveRequestRepository.findById(1L))
                    .thenReturn(Optional.of(request));

            assertThrows(BusinessException.class, () ->
                    leaveRequestService.cancelLeave(1L));
        }
    }

    @Nested
    @DisplayName("Get Pending Leave")
    class GetPendingLeave {

        private List<LeaveRequest> validLeaveRequest(LeaveStatus status) {
            Employee employee = new Employee();
            employee.setId(1L);

            LeaveRequest request = new LeaveRequest();
            request.setId(10L);
            request.setEmployee(employee);
            request.setFromDate(LocalDate.now().plusDays(1));
            request.setToDate(LocalDate.now().plusDays(2));
            request.setStatus(status);
            request.setApprovals(new ArrayList<>());

            return List.of(request);
        }

        @Test
        void shouldReturnPendingLeaves_forHod() throws Exception {


            when(leaveRequestRepository.findAllPendingLeaveForHOD()).thenReturn(validLeaveRequest(LeaveStatus.HOD_PENDING));
            List<LeaveRequestDto> result =
                    leaveRequestService.getPendingLeaves(Role.HOD.toString());

            assertEquals(1, result.size());
        }

        @Test
        void shouldReturnPendingLeaves_forHr() throws Exception {

            when(leaveRequestRepository.findAllPendingLeaveForHR()).thenReturn(validLeaveRequest(LeaveStatus.HOD_APPROVED));


            List<LeaveRequestDto> result =
                    leaveRequestService.getPendingLeaves(Role.HR.toString());

            assertEquals(1, result.size());
        }

        @Test
        void shouldThrowException_forInvalidRole() {
            assertThrows(BusinessException.class, () ->
                    leaveRequestService.getPendingLeaves("EMPLOYEE"));
        }
    }
}
