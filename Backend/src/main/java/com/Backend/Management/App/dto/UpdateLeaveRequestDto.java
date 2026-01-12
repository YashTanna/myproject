package com.Backend.Management.App.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateLeaveRequestDto {

    @NotEmpty(message = "Reason can not be Empty")
    private String reason;

    @NotNull(message = "FromDate can not be null")
    @Future(message = "FromDate must be future date")
    private LocalDate fromDate;

    @NotNull(message = "FromDate can not be null")
    @Future(message = "ToDate must be future date")
    private LocalDate toDate;

}
