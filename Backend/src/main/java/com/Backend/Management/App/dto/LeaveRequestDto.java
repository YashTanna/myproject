package com.Backend.Management.App.dto;

import com.Backend.Management.App.model.LeaveDuration;
import com.Backend.Management.App.model.LeaveStatus;
import com.Backend.Management.App.model.LeaveType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
public class LeaveRequestDto {

    private Long id;

    @NotNull(message = "Employee Id can not be null")
    private Long employeeId;

    private String name;

    private String department;

    @NotNull(message = "Leave type can not be null")
    private LeaveType leaveType;

    @NotNull(message = "From Date can not be null")
    @Future(message = "From Date must be future date")
    private LocalDate fromDate;

    @NotNull(message = "To Date can not be null")
    @Future(message = "To Date must be future date")
    private LocalDate toDate;

    @NotNull(message = "Reason can not be null")
    private String reason;

    @NotNull(message = "Requested Days can not be null")
    @Positive(message = "Requested Days must be positive")
    private double requestedDays;

    @NotNull(message = "Status can not be null")
    private LeaveStatus status;

    @NotNull(message = "Requested At can not be null")
    private LocalDateTime requestedAt;

    private LeaveDuration leaveDuration;

    //    @NotNull(message = "Approval  can not be null")
    private List<LeaveApprovalDto> approvalDto;

    public LeaveRequestDto(Long id, Long employeeId, String name, String department,
                           LeaveType leaveType, LocalDate fromDate, LocalDate toDate,
                           String reason, double requestedDays, LeaveStatus status,
                           LocalDateTime requestedAt, LeaveDuration leaveDuration) {
        this.id = id;
        this.employeeId = employeeId;
        this.name = name;
        this.department = department;
        this.leaveType = leaveType;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.reason = reason;
        this.requestedDays = requestedDays;
        this.status = status;
        this.requestedAt = requestedAt;
        this.leaveDuration = leaveDuration;
    }


}
