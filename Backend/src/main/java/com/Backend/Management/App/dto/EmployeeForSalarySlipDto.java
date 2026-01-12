package com.Backend.Management.App.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EmployeeForSalarySlipDto {
    private Long id;
    private Double baseSalary;
}
