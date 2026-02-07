package com.Backend.Management.App.bootstrap;

import com.Backend.Management.App.dto.AddressDto;
import com.Backend.Management.App.dto.EmployeeDto;
import com.Backend.Management.App.model.Address;
import com.Backend.Management.App.model.Employee;
import com.Backend.Management.App.model.Role;
import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.repository.LeavePolicyRepository;
import com.Backend.Management.App.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Profile("!test")
@Order(2) // ✅ Runs after LeavePolicyInitializer
public class EmployeeInitializer implements ApplicationRunner {

    private final EmployeeRepository employeeRepository;
    private final EmployeeService employeeService;
    private final LeavePolicyRepository leavePolicyRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        // Prevent duplicate seeding
        if (employeeRepository.count() > 0) {
            return;
        }

        // Safety check (VERY important)
        if (leavePolicyRepository.count() == 0) {
            throw new IllegalStateException("Leave policies must exist before creating employees");
        }

        employeeService.createEmployee(createEmployeeDto(
                "Yash", "EMP002", Role.ADMIN, "9429735431"
        ));
        employeeService.createEmployee(createEmployeeDto(
                "Harsh", "EMP003", Role.MANAGER, "9429735432"
        ));
        employeeService.createEmployee(createEmployeeDto(
                "Parth", "EMP004", Role.HR, "9429735433"
        ));
        employeeService.createEmployee(createEmployeeDto(
                "Sanjana", "EMP005", Role.HOD, "9429735434"
        ));
        employeeService.createEmployee(createEmployeeDto(
                "Heet", "EMP006", Role.EMPLOYEE, "9429735435", "yashtanna0505@gmail.com"
        ));
        System.out.println("✅ Employees seeded");
    }

    private Employee createEmployee(String name, String code, Role role, String phone) {

        Employee emp = new Employee();
        emp.setFirstName(name);
        emp.setLastName("Test");
        emp.setEmail(name.toLowerCase() + "@test.com");
        emp.setPhone(phone);
        emp.setDepartment("IT");
        emp.setDesignation(role.name());
        emp.setEmployeeCode(code);
        emp.setPasswordHash(passwordEncoder.encode("test@123"));
        emp.setDateOfJoining(LocalDate.now().minusMonths(6));
        emp.setDateOfBirth(LocalDate.now().minusYears(25));
        emp.setBaseSalary(40000);
        emp.setActive(true);
        emp.setRole(Set.of(role));

        Address address = new Address();
        address.setStreet("Dev Street");
        address.setCity("Dev City");
        address.setState("Dev State");
        address.setPincode("111111");
        address.setCountry("India");

        emp.setAddress(address);
        return emp;
    }

    private EmployeeDto createEmployeeDto(String name, String code, Role role, String phone) {

        EmployeeDto emp = new EmployeeDto();
        emp.setFirstName(name);
        emp.setLastName("Test");
        emp.setEmail(name.toLowerCase() + "@test.com");
        emp.setPhone(phone);
        emp.setDepartment("IT");
        emp.setDesignation(role.name());
        emp.setEmployeeCode(code);
        emp.setPasswordHash(passwordEncoder.encode("test@123"));
        emp.setDateOfJoining(LocalDate.now().minusMonths(6));
        emp.setDateOfBirth(LocalDate.now().minusYears(25));
        emp.setBaseSalary(40000);
        emp.setActive(true);
        emp.setRole(Set.of(role));

        AddressDto address = new AddressDto();
        address.setStreet("Dev Street");
        address.setCity("Dev City");
        address.setState("Dev State");
        address.setPincode("111111");
        address.setCountry("India");

        emp.setAddress(address);
        return emp;
    }

    private EmployeeDto createEmployeeDto(String name, String code, Role role, String phone, String email) {

        EmployeeDto emp = new EmployeeDto();
        emp.setFirstName(name);
        emp.setLastName("Test");
        emp.setEmail(email);
        emp.setPhone(phone);
        emp.setDepartment("IT");
        emp.setDesignation(role.name());
        emp.setEmployeeCode(code);
        emp.setPasswordHash(passwordEncoder.encode("test@123"));
        emp.setDateOfJoining(LocalDate.now().minusMonths(6));
        emp.setDateOfBirth(LocalDate.now().minusYears(25));
        emp.setBaseSalary(40000);
        emp.setActive(true);
        emp.setRole(Set.of(role));

        AddressDto address = new AddressDto();
        address.setStreet("Dev Street");
        address.setCity("Dev City");
        address.setState("Dev State");
        address.setPincode("111111");
        address.setCountry("India");

        emp.setAddress(address);
        return emp;
    }
}
