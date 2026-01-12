package com.Backend.Management.App.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubordinateDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String employeeCode;
    private String phone;
}
