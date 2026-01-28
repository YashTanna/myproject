package com.Backend.Management.App.dto;

import com.Backend.Management.App.model.LeaveDuration;
import com.Backend.Management.App.model.LeaveType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateLeaveRequestDto {

    @NotNull(message = "Leave type must not be null")
    private LeaveType leaveType;

    @NotNull(message = "FromDate can not be null")
    @Future(message = "From date must be future date")
    private LocalDate fromDate;

    @NotNull(message = "ToDate can not be null")
    @Future(message = "To date must be future date")
    private LocalDate toDate;

    private LeaveDuration leaveDuration;

    @NotBlank(message = "Reason must not be empty")
    private String reason;
}
