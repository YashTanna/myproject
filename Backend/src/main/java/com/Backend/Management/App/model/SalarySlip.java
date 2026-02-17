package com.Backend.Management.App.model;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "salary_slips", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"employee_id", "year", "month"})
})
public class SalarySlip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    @JsonIgnore
    private Employee employee;

    @Column(nullable = false)
    private int year;

    @Column(nullable = false)
    private int month;

    @Column(nullable = false)
    private double baseSalary;

    @Column(nullable = false)
    private double paidLeaveEncashmentDays;

    @Column(nullable = false)
    private double paidLeaveEncashmentAmount;

    @Column(nullable = false)
    private double totalEarning;

    @Column(nullable = false)
    private double paidLeaveDays;

    @Column(nullable = false)
    private double unpaidLeaveDays;

    private double pfEmployee;

    private double pfEmployer;

    private double professionalTax;

    private double deductions;

    private double netSalary;

    private LocalDateTime generatedAt = LocalDateTime.now();

    @ManyToMany
    @JoinTable(
            name = "salary_slip_leave_requests",
            joinColumns = @JoinColumn(name = "salary_slip_id"),
            inverseJoinColumns = @JoinColumn(name = "leave_request_id")
    )
    private List<LeaveRequest> leaveRequests = new ArrayList<>();

    @Version
    private Long version;
}
