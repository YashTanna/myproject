package com.Backend.Management.App.dto;

import com.Backend.Management.App.model.Role;

import java.util.Set;

public interface EmployeeMinimalView {
    Long getId();

    String getFirstName();

    String getLastName();

    String getEmail();

    String getEmployeeCode();

    String getDepartment();

    String getDesignation();

    Set<Role> getRole();

    boolean isActive();
}

/*
* // For GET /employees/basic endpoint
public class EmployeeBasicDto {
    private Long id;
    private String fullName;
    private String email;
    private String department;
    private String designation;
    private String employeeCode; // Helpful for search
    private String profilePicture; // Optional
}
* */