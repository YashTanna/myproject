package com.Backend.Management.App.dto;

import com.Backend.Management.App.model.LeaveStatus;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class LeaveApprovalDto {

    private Long id;

    @NotNull(message = "Approver Id can not be null")
    private Long approverId;

    @NotNull(message = "Leave Request Id can not be null")
    private Long leaveRequestId;

    @NotNull(message = "ApprovedFrom Date can not be null")
    @Future(message = "ApprovedFrom must be future date")
    private LocalDate approvedFrom;

    @NotNull(message = "ApprovedTo Date can not be null")
    @Future(message = "ApprovedTo must be future date")
    private LocalDate approvedTo;

    @NotNull(message = "Approved Days can not be null")
    @PositiveOrZero(message = "Approved Days must be positive or zero")
    private double approvedDays;

    @NotNull(message = "Rejected must not be null")
    private boolean rejected;

    private Double approvedPaidDays;

    private Double approvedUnpaidDays;

    @NotEmpty(message = "Comment can not be Empty")
    private String comment;

    @NotNull(message = "ApprovedAt can not be null")
    private LocalDateTime approvedAt;

    @NotNull(message = "Resulting status can not be null")
    private LeaveStatus resultingStatus;
}
