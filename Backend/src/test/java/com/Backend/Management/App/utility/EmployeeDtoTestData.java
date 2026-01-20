package com.Backend.Management.App.utility;

import com.Backend.Management.App.dto.AddressDto;
import com.Backend.Management.App.dto.EmergencyContactDto;
import com.Backend.Management.App.dto.EmployeeDto;
import com.Backend.Management.App.model.Gender;
import com.Backend.Management.App.model.Role;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public class EmployeeDtoTestData {

    public static EmployeeDto createValidEmployeeDto() {
        EmployeeDto dto = new EmployeeDto();

        dto.setId(1L);
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setEmail("john.doe@company.com");
        dto.setPhone("+919876543210");
        dto.setPasswordHash("password123");
        dto.setDepartment("Engineering");
        dto.setDesignation("Software Engineer");
        dto.setEmployeeCode("EMP001");
        dto.setDateOfJoining(LocalDate.of(2022, 1, 10));
        dto.setDateOfBirth(LocalDate.of(1995, 5, 20));
        dto.setGender(Gender.MALE);
        dto.setBaseSalary(75000.00);
        dto.setRole(Set.of(Role.EMPLOYEE));
        dto.setAddress(createAddress());
        dto.setActive(true);
        dto.setEmergencyContact(createEmergencyContacts());
//        dto.setManagerDto(new ManagerDto(10L, "Manager Name"));
//        dto.setSubordinates(List.of(new SubordinateDto(2L, "Subordinate One")));

        return dto;
    }

    private static AddressDto createAddress() {
        return new AddressDto(
                "Street 1",
                "City",
                "State",
                "Country",
                "560001"
        );
    }

    private static List<EmergencyContactDto> createEmergencyContacts() {
        return List.of(
                new EmergencyContactDto(
                        "Jane Doe",
                        "+919876543211",
                        "Sister"
                )
        );
    }
}

/*
* @Test
void shouldCreateEmployeeSuccessfully_withoutManager() {

    // given
    EmployeeDto dto = new EmployeeDto();
    dto.setFirstName("Yash");
    dto.setLastName("Tanna");
    dto.setEmail("yash@test.com");
    dto.setPhone("9999999999");
    dto.setDepartment("IT");
    dto.setDesignation("Developer");
    dto.setEmployeeCode("EMP001");
    dto.setPasswordHash("hashed");
    dto.setBaseSalary(50000);
    dto.setDateOfBirth(LocalDate.of(2000, 1, 1));

    Employee mappedEmployee = new Employee();
    mappedEmployee.setId(1L);

    Employee savedEmployee = new Employee();
    savedEmployee.setId(1L);

    EmployeeDto expectedDto = new EmployeeDto();
    expectedDto.setId(1L);

    mapperMock = Mockito.mockStatic(Mapper.class);

    mapperMock.when(() -> Mapper.dtoToEmployee(dto, null))
              .thenReturn(mappedEmployee);

    mapperMock.when(() -> Mapper.EmployeeToDto(savedEmployee))
              .thenReturn(expectedDto);

    when(repo.saveAndFlush(mappedEmployee)).thenReturn(savedEmployee);

    // when
    EmployeeDto result = employeeService.createEmployee(dto);

    // then
    assertNotNull(result);
    assertEquals(1L, result.getId());

    verify(repo).saveAndFlush(mappedEmployee);
    verify(service).createByEmployeeId(
            isNull(),
            eq(1L),
            eq(LocalDate.now().getYear())
    );

    mapperMock.close();
}

* */
