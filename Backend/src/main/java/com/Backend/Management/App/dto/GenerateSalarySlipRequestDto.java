package com.Backend.Management.App.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class GenerateSalarySlipRequestDto {

    @NotNull(message = "Employee Id can not be null")
    private Long emoloyeeId;

    @Positive(message = "Year must be Positive")
    private int year;

    @Positive(message = "Month must be Positive")
    private int month;
}
