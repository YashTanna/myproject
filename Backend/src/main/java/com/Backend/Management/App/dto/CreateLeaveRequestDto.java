package com.Backend.Management.App.dto;

import com.Backend.Management.App.model.LeaveDuration;
import com.Backend.Management.App.model.LeaveStatus;
import com.Backend.Management.App.model.LeaveType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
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

    private LeaveStatus leaveStatus = LeaveStatus.HOD_PENDING;

    public CreateLeaveRequestDto(LeaveType leaveType, LocalDate fromDate, LocalDate toDate, LeaveDuration leaveDuration, String reason) {
        this.leaveType = leaveType;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.leaveDuration = leaveDuration;
        this.reason = reason;
    }
}
