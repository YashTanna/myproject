package com.Backend.Management.App.dto;

import com.Backend.Management.App.model.LeaveType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class LeaveSummaryDto {

    @NotNull(message = "Leave type can not be null")
    private LeaveType leaveType;

    @PositiveOrZero(message = "Allocated Days must be positive or zero")
    private int allocatedDays;

    @PositiveOrZero(message = "Used Days must be positive or zero")
    private int usedDays;

    @PositiveOrZero(message = "Remaining Days must be positive or zero")
    private int remainingDays;

}
