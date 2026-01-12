package com.Backend.Management.App.service;

import com.Backend.Management.App.dto.AddressDto;
import com.Backend.Management.App.dto.EmergencyContactDto;
import com.Backend.Management.App.dto.EmployeeDto;
import com.Backend.Management.App.model.Gender;
import com.Backend.Management.App.model.Role;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@SpringBootTest
@ActiveProfiles("test")
public class EmployeeServiceTest {

    @Autowired
    private EmployeeService service;

    private EmployeeDto buildValidEmployeeDto(){
        AddressDto addressDto = new AddressDto(
                "SVKD",
                "SVKD",
                "GUJRAT",
                "380011",
                "India"
        );

        EmergencyContactDto emergencyContactDto = new EmergencyContactDto(
                "Father",
                "Parent",
                "+912583697896"
        );

        EmployeeDto dto = new EmployeeDto();
        dto.setFirstName("Yash");
        dto.setLastName("Tanna");
        dto.setEmail("yash@gmail.com");
        dto.setPhone("+912589632563");
        dto.setPasswordHash("password");
        dto.setDepartment("IT");
        dto.setDesignation("Intern");
        dto.setEmployeeCode("EMP001");
        dto.setDateOfJoining(LocalDate.now());
        dto.setDateOfBirth(LocalDate.of(2005,2,5));
        dto.setGender(Gender.MALE);
        dto.setBaseSalary(50000);
        dto.setRole(Set.of(Role.EMPLOYEE));
        dto.setAddress(addressDto);
        dto.setActive(true);
        dto.setEmergencyContact(List.of(emergencyContactDto));
        return dto;
    }

    @Test
    void shouldCreateEmployeeSuccessfully(){

        EmployeeDto created =  service.createEmployee(buildValidEmployeeDto());
        Assertions.assertNotNull(created);
        System.out.println(created);

    }

}
