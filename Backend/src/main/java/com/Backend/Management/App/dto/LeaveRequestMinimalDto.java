package com.Backend.Management.App.dto;

import com.Backend.Management.App.model.LeaveDuration;
import com.Backend.Management.App.model.LeaveType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LeaveRequestMinimalDto {

    private Long id;

    @NotNull(message = "Leave type can not be null")
    private LeaveType leaveType;

    @NotNull(message = "From Date can not be null")
    private LocalDate fromDate;

    @NotNull(message = "To Date can not be null")
    private LocalDate toDate;

    private LeaveDuration leaveDuration;

    @PositiveOrZero(message = "Approved Days must be positive or zero")
    private double approvedDays;
}
