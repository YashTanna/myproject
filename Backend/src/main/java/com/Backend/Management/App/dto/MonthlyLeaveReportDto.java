package com.Backend.Management.App.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor

@ToString
public class MonthlyLeaveReportDto {

    private Long employeeId;
    private String name;
    private String department;
    private Long casualLeaves;
    private Long sickLeaves;
    private Long unpaidLeaves;
    private Long totalPaidLeaves;

//    public MonthlyLeaveReportDto(Long employeeId, String name, String department, Long casualLeaves, Long sickLeaves, Long unpaidLeaves, Long totalPaidLeaves) {
//        this.employeeId = employeeId;
//        this.name = name;
//        this.department = department;
//        this.casualLeaves = casualLeaves;
//        this.sickLeaves = sickLeaves;
//        this.unpaidLeaves = unpaidLeaves;
//        this.totalPaidLeaves = totalPaidLeaves;
//    }

    public MonthlyLeaveReportDto(Object employeeId, String name, String department,
                                 Object casualLeaves, Object sickLeaves,
                                 Object unpaidLeaves, Object totalPaidLeaves) {
        // Convert Object/Number to Long safely
        this.employeeId = (employeeId instanceof Number n) ? n.longValue() : null;
        this.name = name;
        this.department = department;
        this.casualLeaves = (casualLeaves instanceof Number n) ? n.longValue() : 0L;
        this.sickLeaves = (sickLeaves instanceof Number n) ? n.longValue() : 0L;
        this.unpaidLeaves = (unpaidLeaves instanceof Number n) ? n.longValue() : 0L;
        this.totalPaidLeaves = (totalPaidLeaves instanceof Number n) ? n.longValue() : 0L;
    }
}
