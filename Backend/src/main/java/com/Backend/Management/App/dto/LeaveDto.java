package com.Backend.Management.App.dto;

import com.Backend.Management.App.model.LeaveStatus;
import com.Backend.Management.App.model.LeaveType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class LeaveDto {

    private Long id;

    @NotNull(message = "Employee Id can not be null")
    private Long employeeId;

    @NotNull(message = "Leave type can not be null")
    private LeaveType leaveType;

    @NotNull(message = "FromDate can not be null")
    @Future(message = "FromDate must be future date")
    private LocalDate fromDate;

    @NotNull(message = "To Date can not be null")
    @Future(message = "ToDate must be future date")
    private LocalDate toDate;

    @Positive(message = "Requesed Days must be positive")
    private int requestedDays;

    @NotNull(message = "Reason can not be null")
    private String reason;

    @NotNull(message = "Status can not be null")
    private LeaveStatus status;

    @NotNull(message = "Hr Comment can not be null")
    private String hrComment;

    @NotNull(message = "Requested At can not be null")
    private LocalDateTime requestedAt;

    @NotNull(message = "Updated At can not be null")
    private LocalDateTime updatedAt;

    @PositiveOrZero(message = "Total Approved Days must be positive or zero")
    private int totalApprovedDays;

    @NotNull(message = "Approvals can not be null")
    private List<LeaveApprovalDto> approvals;

}
