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
