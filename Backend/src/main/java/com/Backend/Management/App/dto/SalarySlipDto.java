package com.Backend.Management.App.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SalarySlipDto {

    private Long id;

    @NotNull(message = "Employee Id can not be null")
    private Long employeeId;

    private int year;

    private int month;

//    @NotNull(message = "Gross Salary can not be null")
//    @Positive(message = "Gross Salary must be positive")
//    private Double grossSalary;

    @PositiveOrZero(message = "Paid Leaves Days must be positive or zero")
    private double paidLeaveDays;

    @PositiveOrZero(message = "Unpaid Leaves Days must be positive or zero")
    private double unpaidLeaveDays;

    private double pfEmployee;

    private double pfEmployer;

    private double professionalTax;

    @NotNull(message = " can not be null")
    @PositiveOrZero(message = "Deduction must be positive or zero")
    private Double deduction;

    @NotNull(message = " can not be null")
    @PositiveOrZero(message = "Net Salary must be positive or zero")
    private Double netSalary;

    @NotNull(message = " can not be null")
    private LocalDateTime generatedAt;

    @NotNull(message = " can not be null")
    List<LeaveRequestMinimalDto> leaveRequests;

    private double baseSalary;

    private double totalEarning;

    private double paidLeaveEncashmentAmount;

    private double paidLeaveEncashmentDays;

    @Override
    public String toString() {
        return "SalarySlipDto{" +
                "id=" + id +
                ", employeeId=" + employeeId +
                ", year=" + year +
                ", month=" + month +
                ", paidLeaveDays=" + paidLeaveDays +
                ", unpaidLeaveDays=" + unpaidLeaveDays +
                ", pfEmployee=" + pfEmployee +
                ", pfEmployer=" + pfEmployer +
                ", professionalTax=" + professionalTax +
                ", deduction=" + deduction +
                ", netSalary=" + netSalary +
                ", generatedAt=" + generatedAt +
                ", baseSalary=" + baseSalary +
                ", totalEarning=" + totalEarning +
                ", paidLeaveEncashmentAmount=" + paidLeaveEncashmentAmount +
                ", paidLeaveEncashmentDays=" + paidLeaveEncashmentDays +
                '}';
    }
}
