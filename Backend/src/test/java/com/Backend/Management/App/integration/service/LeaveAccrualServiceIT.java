package com.Backend.Management.App.integration.service;

import com.Backend.Management.App.model.Address;
import com.Backend.Management.App.model.Employee;
import com.Backend.Management.App.model.EmployeeLeaveBalance;
import com.Backend.Management.App.model.LeaveType;
import com.Backend.Management.App.repository.EmployeeLeaveBalanceRepository;
import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.service.LeaveAccrualService;
import com.Backend.Management.App.service.helper.WorkingDayCalculator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LeaveAccrualServiceIT {

    @Autowired
    private LeaveAccrualService leaveAccrualService;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EmployeeLeaveBalanceRepository balanceRepository;

    @MockBean
    private WorkingDayCalculator workingDayCalculator;

    // =========================
    // TESTS
    // =========================

    @Test
    void shouldCreateBalanceAndCreditPL_ForActiveEmployee() {
        Employee emp = createValidEmployee("IT", true);

        YearMonth lastMonth = YearMonth.now().minusMonths(1);

        when(workingDayCalculator.calculateEffectiveWorkingDays(
                emp, lastMonth.getYear(), lastMonth.getMonthValue()))
                .thenReturn(22.0);

        leaveAccrualService.runMonthlyPLAccrual();

        EmployeeLeaveBalance balance =
                balanceRepository.findByLeaveTypeAndEmployeeIdAndYear(
                                LeaveType.PL, emp.getId(), lastMonth.getYear())
                        .orElseThrow();

        assertEquals(1, balance.getAllocatedDays());
        assertEquals(2, balance.getAccrualAccumulator());
    }

    @Test
    void shouldIgnoreInactiveEmployee() {

        deleteAllEmployees();

        createValidEmployee("IT", false);

        leaveAccrualService.runMonthlyPLAccrual();

        assertTrue(balanceRepository.findAll().isEmpty());
    }

    @Test
    void shouldAccumulateAndConvertToPL_WhenBalanceExists() {
        Employee emp = createValidEmployee("IT", true);
        YearMonth lastMonth = YearMonth.now().minusMonths(1);

        EmployeeLeaveBalance existing = new EmployeeLeaveBalance();
        existing.setEmployee(emp);
        existing.setYear(lastMonth.getYear());
        existing.setLeaveType(LeaveType.PL);
        existing.setAllocatedDays(2);
        existing.setUsedDays(0);
        existing.setAccrualAccumulator(15);

        balanceRepository.save(existing);

        when(workingDayCalculator.calculateEffectiveWorkingDays(
                emp, lastMonth.getYear(), lastMonth.getMonthValue()))
                .thenReturn(10.0);

        leaveAccrualService.runMonthlyPLAccrual();

        EmployeeLeaveBalance updated =
                balanceRepository.findByLeaveTypeAndEmployeeIdAndYear(
                                LeaveType.PL, emp.getId(), lastMonth.getYear())
                        .orElseThrow();

        assertEquals(3, updated.getAllocatedDays());
        assertEquals(5, updated.getAccrualAccumulator());
    }

    @Test
    void shouldApplyProductionRule() {
        Employee emp = createValidEmployee("PRODUCTION", true);
        YearMonth lastMonth = YearMonth.now().minusMonths(1);

        when(workingDayCalculator.calculateEffectiveWorkingDays(
                emp, lastMonth.getYear(), lastMonth.getMonthValue()))
                .thenReturn(16.0);

        leaveAccrualService.runMonthlyPLAccrual();

        EmployeeLeaveBalance balance =
                balanceRepository.findByLeaveTypeAndEmployeeIdAndYear(
                                LeaveType.PL, emp.getId(), lastMonth.getYear())
                        .orElseThrow();

        assertEquals(1, balance.getAllocatedDays());
        assertEquals(0, balance.getAccrualAccumulator());
    }

    // =========================
    // HELPER METHODS
    // =========================

    private Employee createValidEmployee(String department, boolean active) {
        Employee emp = new Employee();
        emp.setFirstName("John");
        emp.setLastName("Doe");
        emp.setEmail("john" + System.nanoTime() + "@test.com");
        emp.setPhone("999999" + System.nanoTime());
        emp.setDepartment(department);
        emp.setDesignation("Developer");
        emp.setEmployeeCode("EMP" + System.nanoTime());
        emp.setPasswordHash("hashed");
        emp.setDateOfJoining(LocalDate.now().minusYears(1));
        emp.setDateOfBirth(LocalDate.now().minusYears(25));
        emp.setBaseSalary(50000);
        emp.setActive(active);

        Address address = new Address();
        address.setCity("Pune");
        address.setState("MH");
        address.setCountry("India");
        address.setPincode("411001");
        address.setStreet("Test Street");

        emp.setAddress(address);

        return employeeRepository.save(emp);
    }

    public void deleteAllEmployees() {
        balanceRepository.deleteAll();
        employeeRepository.deleteAll();
    }
}