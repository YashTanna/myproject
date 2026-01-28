package com.Backend.Management.App.model;

import jakarta.persistence.*;

@Entity
@Table(name = "leave_policies", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"leave_type"})
})

public class LeavePolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "leave_type", nullable = false, unique = true)
    private LeaveType leaveType;

    @Column(nullable = false)
    private boolean paid;

    @Column(nullable = false)
    private double defaultDaysPerYear;

    public LeavePolicy() {
    }

    public LeavePolicy(Long id, LeaveType leaveType, boolean paid, double defaultDaysPerYear) {
        this.id = id;
        this.leaveType = leaveType;
        this.paid = paid;
        this.defaultDaysPerYear = defaultDaysPerYear;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LeaveType getLeaveType() {
        return leaveType;
    }

    public void setLeaveType(LeaveType leaveType) {
        this.leaveType = leaveType;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public double getDefaultDaysPerYear() {
        return defaultDaysPerYear;
    }

    public void setDefaultDaysPerYear(double defaultDaysPerYear) {
        this.defaultDaysPerYear = defaultDaysPerYear;
    }
}