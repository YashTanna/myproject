package com.Backend.Management.App.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "employee_leave_balances", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"employee_id", "year", "leave_type"})
})
@Data
public class EmployeeLeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // CHANGED: FetchType.LAZY -> FetchType.EAGER
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @Column(nullable = false)
    private int year;

    @Enumerated(EnumType.STRING)
    @Column(name = "leave_type", nullable = false)
    private LeaveType leaveType;

    @Column(nullable = false)
    private double allocatedDays;

    @Column(nullable = false)
    private double usedDays;

    @Column(nullable = false, columnDefinition = "double default 0.0")
    private double accrualAccumulator;

    @Version
    private Long version;

    @PreUpdate
    public void preUpdate() {
    }

    public double getRemainingDays() {
        return allocatedDays - usedDays;
    }
}