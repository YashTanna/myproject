package com.Backend.Management.App.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeBasicDto {
    private Long id;
    private String fullName;
    private String email;
    private String department;
    private String designation;
    private String employeeCode; // Helpful for search
    private String profilePicture; // Optional
}