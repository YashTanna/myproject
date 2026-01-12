package com.Backend.Management.App.dto;

import com.Backend.Management.App.model.Gender;
import com.Backend.Management.App.model.Role;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Data
@ToString(exclude = {"managerDto", "subordinates"})
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
@NoArgsConstructor
public class EmployeeDto {

    private Long id;

    @NotBlank(message = "Firstname must not be Empty.")
    private String firstName;

    @NotBlank(message = "Lastname must not be Empty.")
    private String lastName;

    @Pattern(
            regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$",
            message = "Email must be valid company email"
    )
    private String email;

    @Pattern(
            regexp = "^\\+91[6-9]\\d{9}$",
            message = "Phone number must be in +91XXXXXXXXXX format"
    )
    private String phone;

    @NotBlank
    @Size(min = 5, max = 20, message = "Password must be minimum of 5 letters and maximum of 20 letters")
    private String passwordHash;

    @NotBlank(message = "Department must not be Empty.")
    private String department;

    @NotBlank(message = "Designation can not be Empty.")
    private String designation;

    @NotBlank(message = "Employee code must not be Empty.")
    private String employeeCode;

    private LocalDate dateOfJoining;

    @NotNull(message = "Date of birth can not be Empty.")
    @Past(message = "Date of Birth must be past date.")
    private LocalDate dateOfBirth;

    @NotNull(message = "Gender can not be Empty.")
    private Gender gender;

    @NotNull(message = "Base salary can not be Empty.")
    @Positive(message = "Base salary must be positive")
    private double baseSalary;

    @NotNull
    @Size(min = 1, message = "There must be one role for employee")
    private Set<Role> role;

    @NotNull(message = "Address can not be Empty.")
    private AddressDto address;

    private boolean isActive;

    private List<EmergencyContactDto> emergencyContact = new ArrayList<>();

    private ManagerDto managerDto;

    private List<SubordinateDto> subordinates = new ArrayList<>();

    public EmployeeDto(Long id, String firstName, String lastName, String email, String phone, String passwordHash, String department, String designation, String employeeCode, LocalDate dateOfJoining, LocalDate dateOfBirth, Gender gender, double baseSalary, Set<Role> role, AddressDto address, boolean isActive, List<EmergencyContactDto> emergencyContact, ManagerDto managerDto, List<SubordinateDto> subordinates) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.department = department;
        this.designation = designation;
        this.employeeCode = employeeCode;
        this.dateOfJoining = dateOfJoining;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.baseSalary = baseSalary;
        this.role = role;
        this.address = address;
        this.isActive = isActive;
        this.emergencyContact = emergencyContact;
        this.managerDto = managerDto;
        this.subordinates = subordinates;
    }
}
