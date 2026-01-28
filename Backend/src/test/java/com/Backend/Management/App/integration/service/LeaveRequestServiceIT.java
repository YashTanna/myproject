package com.Backend.Management.App.integration.service;

import com.Backend.Management.App.dto.CreateLeaveRequestDto;
import com.Backend.Management.App.dto.LeaveRequestDto;
import com.Backend.Management.App.exception.BusinessException;
import com.Backend.Management.App.integration.config.BaseIntegrationTest;
import com.Backend.Management.App.model.*;
import com.Backend.Management.App.repository.EmployeeLeaveBalanceRepository;
import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.repository.LeaveRequestRepository;
import com.Backend.Management.App.service.LeaveRequestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class LeaveRequestServiceIT extends BaseIntegrationTest {

    @Autowired
    private LeaveRequestService leaveRequestService;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EmployeeLeaveBalanceRepository balanceRepository;

    @Autowired
    private LeaveRequestRepository leaveRequestRepository;

    private Employee employee;

    @BeforeEach
    void setup() {
        employee = createEmployee();
        employeeRepository.save(employee);

        EmployeeLeaveBalance balance = new EmployeeLeaveBalance();
        balance.setEmployee(employee);
        balance.setLeaveType(LeaveType.CASUAL);
        balance.setYear(LocalDate.now().getYear());
        balance.setAllocatedDays(5.0);
        balance.setUsedDays(0);

        balanceRepository.save(balance);
    }

    // ---------- TESTS ----------

    @Test
    @DisplayName("Should create FULL day leave successfully")
    void shouldCreateFullDayLeaveSuccessfully() {
        CreateLeaveRequestDto dto = new CreateLeaveRequestDto();
        dto.setFromDate(LocalDate.now().plusDays(1));
        dto.setToDate(LocalDate.now().plusDays(3));
        dto.setLeaveType(LeaveType.CASUAL);
        dto.setLeaveDuration(LeaveDuration.FULL);
        dto.setReason("Vacation");

        LeaveRequestDto result =
                leaveRequestService.createLeaveRequest(employee.getId(), dto);

        assertNotNull(result);
        assertEquals(3.0, result.getRequestedDays());
        assertEquals(LeaveDuration.FULL, result.getLeaveDuration());
        assertEquals(LeaveStatus.HOD_PENDING, result.getStatus());
    }

    @Test
    @DisplayName("Should create HALF day leave successfully")
    void shouldCreateHalfDayLeaveSuccessfully() {

        CreateLeaveRequestDto dto = new CreateLeaveRequestDto();
        dto.setFromDate(LocalDate.now().plusDays(1));
        dto.setToDate(LocalDate.now().plusDays(1));
        dto.setLeaveType(LeaveType.CASUAL);
        dto.setLeaveDuration(LeaveDuration.HALF);
        dto.setReason("Personal");

        LeaveRequestDto result =
                leaveRequestService.createLeaveRequest(employee.getId(), dto);

        assertNotNull(result);
        assertEquals(0.5, result.getRequestedDays());   // ✅ ASSERT DTO
        assertEquals(LeaveDuration.HALF, result.getLeaveDuration());
    }


    @Test
    @DisplayName("Should fail when HALF day leave spans multiple days")
    void shouldFail_whenHalfDayWithMultipleDates() {
        CreateLeaveRequestDto dto = new CreateLeaveRequestDto();
        dto.setFromDate(LocalDate.now().plusDays(1));
        dto.setToDate(LocalDate.now().plusDays(2));
        dto.setLeaveType(LeaveType.CASUAL);
        dto.setLeaveDuration(LeaveDuration.HALF);

        assertThrows(BusinessException.class, () ->
                leaveRequestService.createLeaveRequest(employee.getId(), dto));
    }

    @Test
    @DisplayName("Should fail when leave is in the past")
    void shouldFail_whenLeaveInPast() {
        CreateLeaveRequestDto dto = new CreateLeaveRequestDto();
        dto.setFromDate(LocalDate.now().minusDays(1));
        dto.setToDate(LocalDate.now().minusDays(1));
        dto.setLeaveType(LeaveType.CASUAL);
        dto.setLeaveDuration(LeaveDuration.FULL);

        assertThrows(BusinessException.class, () ->
                leaveRequestService.createLeaveRequest(employee.getId(), dto));
    }

    @Test
    @DisplayName("Should fail when leave overlaps existing leave")
    void shouldFail_whenOverlappingLeaveExists() {
        // First leave
        CreateLeaveRequestDto first = new CreateLeaveRequestDto();
        first.setFromDate(LocalDate.now().plusDays(1));
        first.setToDate(LocalDate.now().plusDays(2));
        first.setLeaveType(LeaveType.CASUAL);
        first.setLeaveDuration(LeaveDuration.FULL);

        leaveRequestService.createLeaveRequest(employee.getId(), first);

        // Overlapping leave
        CreateLeaveRequestDto second = new CreateLeaveRequestDto();
        second.setFromDate(LocalDate.now().plusDays(2));
        second.setToDate(LocalDate.now().plusDays(3));
        second.setLeaveType(LeaveType.CASUAL);
        second.setLeaveDuration(LeaveDuration.FULL);

        assertThrows(BusinessException.class, () ->
                leaveRequestService.createLeaveRequest(employee.getId(), second));
    }

//    @Test
//    @DisplayName("Should fail when leave balance is insufficient")
//    void shouldFail_whenLeaveBalanceInsufficient() {
//        EmployeeLeaveBalance balance = balanceRepository.findAll().get(0);
//        balance.setAllocatedDays(5.0);
//        balance.setUsedDays(5);
//        balanceRepository.save(balance);
//
//        CreateLeaveRequestDto dto = new CreateLeaveRequestDto();
//        dto.setFromDate(LocalDate.now().plusDays(1));
//        dto.setToDate(LocalDate.now().plusDays(1));
//        dto.setLeaveType(LeaveType.CASUAL);
//        dto.setLeaveDuration(LeaveDuration.HALF);
//
//        assertThrows(BusinessException.class, () ->
//                leaveRequestService.createLeaveRequest(employee.getId(), dto));
//    }

    @Test
    @DisplayName("Should fail when leave balance is insufficient")
    void shouldFail_whenLeaveBalanceInsufficient() {
        // 1. Setup specific insufficient balance
        EmployeeLeaveBalance balance = balanceRepository.findByLeaveTypeAndEmployeeIdAndYear(
                LeaveType.CASUAL, employee.getId(), LocalDate.now().getYear()
        ).orElseThrow();

        balance.setAllocatedDays(5.0);
        balance.setUsedDays(5); // Balance is now 0.0
        balanceRepository.saveAndFlush(balance);

        // 2. Prepare request for 0.5 days
        CreateLeaveRequestDto dto = new CreateLeaveRequestDto();
        dto.setFromDate(LocalDate.now().plusDays(1));
        dto.setToDate(LocalDate.now().plusDays(1));
        dto.setLeaveType(LeaveType.CASUAL);
        dto.setLeaveDuration(LeaveDuration.HALF);

        // 3. Execution & Assertion
        BusinessException ex = assertThrows(BusinessException.class, () ->
                leaveRequestService.createLeaveRequest(employee.getId(), dto));

        assertTrue(ex.getMessage().contains("Insufficient Leave Balance"));
    }

    @Test
    @DisplayName("Should fail when leave duration is missing")
    void shouldFail_whenLeaveDurationMissing() {
        CreateLeaveRequestDto dto = new CreateLeaveRequestDto();
        dto.setFromDate(LocalDate.now().plusDays(1));
        dto.setToDate(LocalDate.now().plusDays(1));
        dto.setLeaveType(LeaveType.CASUAL);

        assertThrows(BusinessException.class, () ->
                leaveRequestService.createLeaveRequest(employee.getId(), dto));
    }

    // ---------- HELPER ----------

    private Employee createEmployee() {
        Employee emp = new Employee();
        emp.setFirstName("John");
        emp.setLastName("Doe");
        emp.setEmail("john.doe@test.com");
        emp.setPhone("9999999999");
        emp.setDepartment("IT");
        emp.setDesignation("Developer");
        emp.setEmployeeCode("EMP001");
        emp.setPasswordHash("hashed");
        emp.setDateOfJoining(LocalDate.now().minusYears(1));
        emp.setDateOfBirth(LocalDate.now().minusYears(25));
        emp.setBaseSalary(50000);
        emp.setActive(true);
        emp.setRole(Set.of(Role.EMPLOYEE));

        Address address = new Address();
        address.setStreet("Street");
        address.setCity("City");
        address.setState("State");
        address.setPincode("123456");
        address.setCountry("India");

        emp.setAddress(address);
        return emp;
    }
}
