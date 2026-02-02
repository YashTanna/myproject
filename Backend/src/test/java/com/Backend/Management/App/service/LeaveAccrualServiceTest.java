package com.Backend.Management.App.service;

import com.Backend.Management.App.model.Employee;
import com.Backend.Management.App.model.EmployeeLeaveBalance;
import com.Backend.Management.App.model.LeaveType;
import com.Backend.Management.App.repository.EmployeeLeaveBalanceRepository;
import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.repository.LeaveRequestRepository;
import com.Backend.Management.App.service.helper.WorkingDayCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveAccrualServiceTest {

    @Mock
    private EmployeeRepository empRepo;

    @Mock
    private EmployeeLeaveBalanceRepository balanceRepo;

    @Mock
    private LeaveRequestRepository leaveReqRepo;

    @Mock
    private WorkingDayCalculator calculator;

    @InjectMocks
    private LeaveAccrualService leaveAccrualService;

    private Employee activeEmployee;
    private Employee inactiveEmployee;

    @BeforeEach
    void setup() {
        activeEmployee = new Employee();
        activeEmployee.setId(1L);
        activeEmployee.setActive(true);
        activeEmployee.setDepartment("IT");

        inactiveEmployee = new Employee();
        inactiveEmployee.setId(2L);
        inactiveEmployee.setActive(false);
        inactiveEmployee.setDepartment("IT");
    }

    // =======================
    // runMonthlyPLAccrual()
    // =======================

    @Test
    void shouldSkipInactiveEmployees() {
        when(empRepo.findAll()).thenReturn(List.of(inactiveEmployee));

        leaveAccrualService.runMonthlyPLAccrual();

        verify(calculator, never()).calculateEffectiveWorkingDays(any(), anyInt(), anyInt());
        verify(balanceRepo, never()).save(any());
    }

    @Test
    void shouldCreateNewBalanceAndCreditPL_WhenEmployeeWorkedEnoughDays() {
        YearMonth lastMonth = YearMonth.now().minusMonths(1);

        when(empRepo.findAll()).thenReturn(List.of(activeEmployee));
        when(calculator.calculateEffectiveWorkingDays(activeEmployee, lastMonth.getYear(), lastMonth.getMonthValue()))
                .thenReturn(22.0);

        when(balanceRepo.findByLeaveTypeAndEmployeeIdAndYear(
                LeaveType.PL, activeEmployee.getId(), lastMonth.getYear()))
                .thenReturn(Optional.empty());

        leaveAccrualService.runMonthlyPLAccrual();

        ArgumentCaptor<EmployeeLeaveBalance> captor =
                ArgumentCaptor.forClass(EmployeeLeaveBalance.class);

        verify(balanceRepo).save(captor.capture());

        EmployeeLeaveBalance savedBalance = captor.getValue();

        assertEquals(1, savedBalance.getAllocatedDays()); // 22 / 20 = 1 PL
        assertEquals(2, savedBalance.getAccrualAccumulator()); // remainder
        assertEquals(LeaveType.PL, savedBalance.getLeaveType());
        assertEquals(activeEmployee, savedBalance.getEmployee());
    }

    @Test
    void shouldNotCreditPL_WhenWorkedDaysAreLessThanRequired() {
        YearMonth lastMonth = YearMonth.now().minusMonths(1);

        when(empRepo.findAll()).thenReturn(List.of(activeEmployee));
        when(calculator.calculateEffectiveWorkingDays(activeEmployee, lastMonth.getYear(), lastMonth.getMonthValue()))
                .thenReturn(10.0);

        when(balanceRepo.findByLeaveTypeAndEmployeeIdAndYear(
                LeaveType.PL, activeEmployee.getId(), lastMonth.getYear()))
                .thenReturn(Optional.empty());

        leaveAccrualService.runMonthlyPLAccrual();

        ArgumentCaptor<EmployeeLeaveBalance> captor =
                ArgumentCaptor.forClass(EmployeeLeaveBalance.class);

        verify(balanceRepo).save(captor.capture());

        EmployeeLeaveBalance savedBalance = captor.getValue();

        assertEquals(0, savedBalance.getAllocatedDays());
        assertEquals(10.0, savedBalance.getAccrualAccumulator());
    }

    @Test
    void shouldAccumulateWorkedDays_WithExistingBalance() {
        YearMonth lastMonth = YearMonth.now().minusMonths(1);

        EmployeeLeaveBalance existingBalance = new EmployeeLeaveBalance();
        existingBalance.setAllocatedDays(2);
        existingBalance.setAccrualAccumulator(15);

        when(empRepo.findAll()).thenReturn(List.of(activeEmployee));
        when(calculator.calculateEffectiveWorkingDays(activeEmployee, lastMonth.getYear(), lastMonth.getMonthValue()))
                .thenReturn(10.0);

        when(balanceRepo.findByLeaveTypeAndEmployeeIdAndYear(
                LeaveType.PL, activeEmployee.getId(), lastMonth.getYear()))
                .thenReturn(Optional.of(existingBalance));

        leaveAccrualService.runMonthlyPLAccrual();

        ArgumentCaptor<EmployeeLeaveBalance> captor =
                ArgumentCaptor.forClass(EmployeeLeaveBalance.class);

        verify(balanceRepo).save(captor.capture());

        EmployeeLeaveBalance savedBalance = captor.getValue();

        // 15 + 10 = 25 → 1 PL earned, 5 carried forward
        assertEquals(3, savedBalance.getAllocatedDays());
        assertEquals(5, savedBalance.getAccrualAccumulator());
    }

    @Test
    void shouldUseProductionRule_WhenDepartmentIsProduction() {
        YearMonth lastMonth = YearMonth.now().minusMonths(1);

        activeEmployee.setDepartment("PRODUCTION");

        when(empRepo.findAll()).thenReturn(List.of(activeEmployee));
        when(calculator.calculateEffectiveWorkingDays(activeEmployee, lastMonth.getYear(), lastMonth.getMonthValue()))
                .thenReturn(16.0);

        when(balanceRepo.findByLeaveTypeAndEmployeeIdAndYear(
                LeaveType.PL, activeEmployee.getId(), lastMonth.getYear()))
                .thenReturn(Optional.empty());

        leaveAccrualService.runMonthlyPLAccrual();

        ArgumentCaptor<EmployeeLeaveBalance> captor =
                ArgumentCaptor.forClass(EmployeeLeaveBalance.class);

        verify(balanceRepo).save(captor.capture());

        EmployeeLeaveBalance savedBalance = captor.getValue();

        assertEquals(1, savedBalance.getAllocatedDays()); // 16 / 16 = 1
        assertEquals(0, savedBalance.getAccrualAccumulator());
    }
}