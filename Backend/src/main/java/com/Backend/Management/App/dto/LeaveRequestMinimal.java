package com.Backend.Management.App.dto;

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
public class LeaveRequestMinimal{
        Long id;
        LeaveStatus status;
        LocalDate fromDate;
        LocalDate toDate;
        double requestedDays;
        double approvedDays;
        Long employeeId;
}