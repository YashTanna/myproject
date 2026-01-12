package com.Backend.Management.App.dto;

import com.Backend.Management.App.model.LeaveType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class EmployeeLeaveBalanceDto {

    @NotNull(message = "Leave type must not be null")
    private LeaveType leaveType;

    @Positive(message = "Year must be Positive")
    private int year;

    @PositiveOrZero(message = "Allocated Days must be Positive or Zero")
    private double allocatedDays;

    @PositiveOrZero(message = "Used Days must be Positive or Zero")
    private double usedDays;

    @PositiveOrZero(message = "Remaining Days must be Positive or Zero")
    private double remainingDays;

}
