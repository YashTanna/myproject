package com.Backend.Management.App.dto;

import com.Backend.Management.App.model.LeaveDuration;
import com.Backend.Management.App.model.LeaveStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class LeaveRequestMinimal {
    private Long id;
    private LeaveStatus status;
    private LocalDate fromDate;
    private LocalDate toDate;
    private double requestedDays;
    private double approvedDays;
    private Long employeeId;
    private LeaveDuration leaveDuration;
}