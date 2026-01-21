package com.Backend.Management.App.service;

import com.Backend.Management.App.dto.EmployeeLeaveBalanceDto;
import com.Backend.Management.App.exception.BalanceNotFoundException;
import com.Backend.Management.App.exception.EmployeeNotFoundException;
import com.Backend.Management.App.model.*;
import com.Backend.Management.App.repository.EmployeeLeaveBalanceRepository;
import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.repository.LeavePolicyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeLeaveBalanceServiceTest {

    @Mock
    private EmployeeLeaveBalanceRepository repo;

    @Mock
    private LeavePolicyRepository repoPolicy;

    @Mock
    private EmployeeRepository repoEmployee;

    @InjectMocks
    private EmployeeLeaveBalanceService service;

    private Employee employee;

    @BeforeEach
    void setup() {
        employee = new Employee();
        employee.setId(1L);
    }

    // =========================================================
    // createByLeaveType
    // =========================================================

    @Nested
    class CreateByLeaveTypeTests {

        @Test
        void shouldCreateLeaveBalanceSuccessfully() {
            LeavePolicy policy = new LeavePolicy();
            policy.setLeaveType(LeaveType.CASUAL);
            policy.setDefaultDaysPerYear(10);

            when(repoPolicy.findByLeaveType(LeaveType.CASUAL)).thenReturn(policy);
            when(repoEmployee.findById(1L)).thenReturn(Optional.of(employee));

            service.createByLeaveType(1L, 2026, LeaveType.CASUAL);

            verify(repo).save(any(EmployeeLeaveBalance.class));
        }

        @Test
        void shouldThrowEmployeeNotFoundException() {
            when(repoEmployee.findById(1L)).thenReturn(Optional.empty());

            assertThrows(EmployeeNotFoundException.class,
                    () -> service.createByLeaveType(1L, 2026, LeaveType.CASUAL));
        }
    }

    // =========================================================
    // createByEmployeeId
    // =========================================================

    @Nested
    class CreateByEmployeeIdTests {

        @Test
        void shouldThrowException_whenEmployeeAndIdBothNull() {
            assertThrows(IllegalArgumentException.class,
                    () -> service.createByEmployeeId(null, null, 2026));
        }

        @Test
        void shouldCreateBalancesForAllPolicies() {
            LeavePolicy casual = new LeavePolicy();
            casual.setLeaveType(LeaveType.CASUAL);
            casual.setDefaultDaysPerYear(10);

            LeavePolicy sick = new LeavePolicy();
            sick.setLeaveType(LeaveType.SICK);
            sick.setDefaultDaysPerYear(8);

            when(repoPolicy.findAll()).thenReturn(List.of(casual, sick));

            service.createByEmployeeId(employee, null, 2026);

            verify(repo, times(2)).save(any(EmployeeLeaveBalance.class));
        }

        @Test
        void shouldFetchEmployee_whenEmployeeNull() {
            when(repoEmployee.findById(1L)).thenReturn(Optional.of(employee));
            when(repoPolicy.findAll()).thenReturn(List.of());

            service.createByEmployeeId(null, 1L, 2026);

            verify(repoEmployee).findById(1L);
        }
    }

    // =========================================================
    // getByEmployeeId
    // =========================================================

    @Nested
    class GetByEmployeeIdTests {

        @Test
        void shouldReturnEmptyList_whenNoBalances() {
            when(repo.findAllByEmployee_Id(1L)).thenReturn(List.of());

            List<EmployeeLeaveBalanceDto> result =
                    service.getByEmployeeId(1L);

            assertTrue(result.isEmpty());
        }
    }

    // =========================================================
    // Deduction methods
    // =========================================================

    @Nested
    class DeductionMethodTests {

        @Test
        void shouldDeductPaidLeave() {
            EmployeeLeaveBalance balance = new EmployeeLeaveBalance();
            balance.setUsedDays(2);
            balance.setAllocatedDays(10);

            when(repo.findByLeaveTypeAndEmployeeIdAndYear(
                    LeaveType.CASUAL, 1L, 2026))
                    .thenReturn(Optional.of(balance));

            service.deductLeave(1L, LeaveType.CASUAL, 3);

            assertEquals(5, balance.getUsedDays());
            verify(repo).save(balance);
        }

        @Test
        void shouldDeductAllRemainingLeave() {
            EmployeeLeaveBalance balance = new EmployeeLeaveBalance();
            balance.setAllocatedDays(10);
            balance.setUsedDays(4);

            when(repo.findByLeaveTypeAndEmployeeIdAndYear(
                    LeaveType.CASUAL, 1L, 2026))
                    .thenReturn(Optional.of(balance));

            service.deductAllRemainingLeave(1L, LeaveType.CASUAL);

            assertEquals(10, balance.getUsedDays());
        }

        @Test
        void shouldDeductUnpaidLeave() {
            EmployeeLeaveBalance balance = new EmployeeLeaveBalance();
            balance.setUsedDays(1);

            when(repo.findByLeaveTypeAndEmployeeIdAndYear(
                    LeaveType.UNPAID, 1L, 2026))
                    .thenReturn(Optional.of(balance));

            service.deductUnpaidLeave(1L, 2);

            assertEquals(3, balance.getUsedDays());
        }
    }

    // =========================================================
    // processLeaveDeduction
    // =========================================================

    @Nested
    class ProcessLeaveDeductionTests {

        @Test
        void shouldProcessFullyPaidLeave() {
            LeaveApproval approval = new LeaveApproval();
            approval.setApprovedDays(3);

            LeaveRequest request = new LeaveRequest();
            request.setLeaveType(LeaveType.CASUAL);
            request.setEmployee(employee);

            EmployeeLeaveBalance paid = new EmployeeLeaveBalance();
            paid.setAllocatedDays(10);
            paid.setUsedDays(2);

            when(repo.findByLeaveTypeAndEmployeeIdAndYear(
                    LeaveType.CASUAL, 1L, 2026))
                    .thenReturn(Optional.of(paid));

            service.processLeaveDeduction(approval, request, 2026);

            assertEquals(3, approval.getApprovedPaidDays());
            assertEquals(0, approval.getApprovedUnpaidDays());
            assertEquals(5, paid.getUsedDays());
        }

        @Test
        void shouldSplitPaidAndUnpaidLeave() {
            LeaveApproval approval = new LeaveApproval();
            approval.setApprovedDays(6);

            LeaveRequest request = new LeaveRequest();
            request.setLeaveType(LeaveType.CASUAL);
            request.setEmployee(employee);

            EmployeeLeaveBalance paid = new EmployeeLeaveBalance();
            paid.setAllocatedDays(5);
            paid.setUsedDays(3); // remaining = 2

            EmployeeLeaveBalance unpaid = new EmployeeLeaveBalance();
            unpaid.setUsedDays(0);

            when(repo.findByLeaveTypeAndEmployeeIdAndYear(
                    LeaveType.CASUAL, 1L, 2026))
                    .thenReturn(Optional.of(paid));

            when(repo.findByLeaveTypeAndEmployeeIdAndYear(
                    LeaveType.UNPAID, 1L, 2026))
                    .thenReturn(Optional.of(unpaid));

            service.processLeaveDeduction(approval, request, 2026);

            assertEquals(2, approval.getApprovedPaidDays());
            assertEquals(4, approval.getApprovedUnpaidDays());
        }

        @Test
        void shouldThrowException_whenUnpaidInsufficient() {
            LeaveApproval approval = new LeaveApproval();
            approval.setApprovedDays(5);

            LeaveRequest request = new LeaveRequest();
            request.setLeaveType(LeaveType.UNPAID);
            request.setEmployee(employee);

            EmployeeLeaveBalance unpaid = new EmployeeLeaveBalance();
            unpaid.setAllocatedDays(2);
            unpaid.setUsedDays(1); // remaining = 1

            when(repo.findByLeaveTypeAndEmployeeIdAndYear(
                    LeaveType.UNPAID, 1L, 2026))
                    .thenReturn(Optional.of(unpaid));

            assertThrows(IllegalArgumentException.class,
                    () -> service.processLeaveDeduction(approval, request, 2026));
        }
    }
}
