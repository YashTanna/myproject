package com.Backend.Management.App.dto;

import com.Backend.Management.App.model.Gender;
import com.Backend.Management.App.model.Role;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Data
@ToString(exclude = {"manager", "subordinates"})
public class EmployeeResponseDto {

    private Long id;

    private String firstName;

    private String lastName;

    private String email;

    private String phone;

    private String department;

    private String designation;

    private String employeeCode;

    private LocalDate dateOfJoining;

    private LocalDate dateOfBirth;

    private Gender gender;

    private double baseSalary;

    private Set<Role> role;

    private AddressDto address;

    private boolean active;

    private List<EmergencyContactDto> emergencyContact;

    private ManagerDto manager;

    private List<SubordinateDto> subordinates;

}
