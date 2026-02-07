package com.Backend.Management.App.dto;

import com.Backend.Management.App.model.LeaveDuration;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceOverrideDto {
    @NotNull(message = "Employee ID is required")
    private Long empId;

    @NotNull(message = "Date is required")
    @PastOrPresent(message = "Cannot override attendance for a future date")
    private LocalDate date;

    @NotBlank(message = "Reason is required")
    private String reason;

    @NotNull(message = "Attendance type is required")
    private LeaveDuration leaveDuration;
}
