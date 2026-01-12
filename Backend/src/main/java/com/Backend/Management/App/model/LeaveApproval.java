package com.Backend.Management.App.model;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "leave_approvals")
@Data
public class LeaveApproval {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "approver_id")
    @JsonIgnore
    private Employee approver;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "leave_request_id")
    @JsonIgnore
    private LeaveRequest leaveRequest;

    @Column(nullable = false)
    private LocalDateTime approvedAt = LocalDateTime.now();

    private LocalDate approvedFrom;
    private LocalDate approvedTo;

    @Column(nullable = false)
    private double approvedDays;

    @Column(nullable = false)
    private double approvedPaidDays;

    @Column(nullable = false)
    private double approvedUnpaidDays;

    @Column(nullable = false)
    private boolean rejected = false;

    @Column(length = 2000)
    private String comment;

    @Enumerated(EnumType.STRING)
    private LeaveStatus resultingStatus;

    @Version
    private Long version;

}