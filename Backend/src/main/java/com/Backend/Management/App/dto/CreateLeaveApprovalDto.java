package com.Backend.Management.App.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateLeaveApprovalDto {

    @NotNull(message = "Leave Request id can not be null")
    private Long leaveRequestId;

    @NotNull(message = "Approver id can not be null")
    private Long approverId;

    @NotNull(message = "ApprovedFrom can not be null")
    @Future(message = "Selected date must be future date")
    private LocalDate approvedFrom;

    @NotNull(message = "ApprovedTo can not be null")
    @Future(message = "Selected date must be future date")
    private LocalDate approvedTo;

    private double approvedDays;

    @NotNull(message = "Rejected can not be null")
    private boolean rejected;

    @NotBlank(message = "Comment can not be blank or empty")
    private String comment;

}
