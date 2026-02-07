package com.Backend.Management.App.service;

import com.Backend.Management.App.configurer.Mapper;
import com.Backend.Management.App.dto.EmployeeLeaveBalanceDto;
import com.Backend.Management.App.dto.LeaveApprovalDto;
import com.Backend.Management.App.dto.LeaveRequestDto;
import com.Backend.Management.App.exception.BalanceNotFoundException;
import com.Backend.Management.App.exception.EmployeeNotFoundException;
import com.Backend.Management.App.model.*;
import com.Backend.Management.App.repository.EmployeeLeaveBalanceRepository;
import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.repository.LeavePolicyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmployeeLeaveBalanceService {

    private final EmployeeLeaveBalanceRepository repo;
    private final LeavePolicyRepository repoPolicy;
    private final EmployeeRepository repoEmployee;
    private LocalDate today;

    public EmployeeLeaveBalanceService(EmployeeLeaveBalanceRepository repo,
                                       LeavePolicyRepository repoPolicy,
                                       EmployeeRepository repoEmployee) {
        this.repo = repo;
        this.repoPolicy = repoPolicy;
        this.repoEmployee = repoEmployee;
        this.today = LocalDate.now();
    }

    /* ================= CREATE METHODS ================= */

    @Transactional
    public void createByLeaveType(Long empId, int year, LeaveType type) {
        LeavePolicy policy = repoPolicy.findByLeaveType(type);
        Employee employee = repoEmployee.findById(empId)
                .orElseThrow(() -> new EmployeeNotFoundException(empId));

        EmployeeLeaveBalance balance = new EmployeeLeaveBalance();
        balance.setEmployee(employee);
        balance.setYear(year);
        balance.setLeaveType(type);
        balance.setAllocatedDays(policy.getDefaultDaysPerYear());
        balance.setUsedDays(0);

        repo.save(balance);
    }

    @Transactional
    public void createByEmployeeId(Employee employee, Long empId, int year) {
        List<LeavePolicy> policies = repoPolicy.findAll();

        if (employee == null) {
            if (empId == null) {
                throw new IllegalArgumentException("Employee and empId can not be null same time.");
            } else {
                employee = repoEmployee.findById(empId)
                        .orElseThrow(() -> new EmployeeNotFoundException(empId));
            }

        }
        for (LeavePolicy p : policies) {
            EmployeeLeaveBalance balance = new EmployeeLeaveBalance();
            balance.setEmployee(employee);
            balance.setYear(year);
            balance.setLeaveType(p.getLeaveType());
            balance.setAllocatedDays(p.getDefaultDaysPerYear());
            balance.setUsedDays(0);
            repo.save(balance);
        }
    }

    public List<EmployeeLeaveBalanceDto> getByEmployeeId(Long empId) {
        List<EmployeeLeaveBalance> list = repo.findAllByEmployee_Id(empId);
        return list.stream()
                .map(Mapper::EmployeeLeaveBalanceToDto)
                .toList();
    }

    /* ================= DEDUCTION METHODS ================= */

    /**
     * Deducts standard PAID leave (CL / SL etc.)
     */
    @Transactional
    public void deductLeave(Long empId, LeaveType type, double daysToDeduct) {
        EmployeeLeaveBalance balance = repo
                .findByLeaveTypeAndEmployeeIdAndYear(type, empId, today.getYear())
                .orElseThrow(() -> new BalanceNotFoundException(empId, type));

        balance.setUsedDays(balance.getUsedDays() + daysToDeduct);
        repo.save(balance);
    }

    /**
     * Consumes ALL remaining paid leave of a type
     * (used when converting excess to unpaid).
     */
    @Transactional
    public void deductAllRemainingLeave(Long empId, LeaveType type) {
        EmployeeLeaveBalance balance = repo
                .findByLeaveTypeAndEmployeeIdAndYear(type, empId, today.getYear())
                .orElseThrow(() -> new BalanceNotFoundException(empId, type));

        balance.setUsedDays(balance.getAllocatedDays());
        repo.save(balance);
    }

    /**
     * Deducts LWP leave.
     */
    @Transactional
    public void deductUnpaidLeave(Long empId, double days) {
        EmployeeLeaveBalance balance = repo
                .findByLeaveTypeAndEmployeeIdAndYear(LeaveType.LWP, empId, today.getYear())
                .orElseThrow(() -> new BalanceNotFoundException(empId, LeaveType.LWP));

        balance.setUsedDays(balance.getUsedDays() + days);
        repo.save(balance);
    }

    /* ================= MAIN BUSINESS METHOD ================= */

    /**
     * FINAL leave deduction logic.
     * This method MUST be called ONLY after HR approval.
     */
    @Transactional
    public void processLeaveDeduction(
            LeaveApproval approval,
            LeaveRequest request,
            int year
    ) {
        double approvedDays = approval.getApprovedDays();
        LeaveType leaveType = request.getLeaveType();
        Long empId = request.getEmployee().getId();

        if (leaveType == LeaveType.LWP) {
            EmployeeLeaveBalance unpaid = repo.findByLeaveTypeAndEmployeeIdAndYear(LeaveType.LWP, empId, year).orElseThrow(() -> new BalanceNotFoundException(empId, LeaveType.LWP));
            double remainingUnpaid = unpaid.getRemainingDays();
            if (remainingUnpaid < approvedDays)
                throw new IllegalArgumentException("Insufficient unpaid leave balance");

            approval.setApprovedPaidDays(0);
            approval.setApprovedUnpaidDays(approvedDays);
            unpaid.setUsedDays(unpaid.getUsedDays() + approvedDays);
            repo.save(unpaid);
            return;
        }

        EmployeeLeaveBalance paidBalance =
                repo.findByLeaveTypeAndEmployeeIdAndYear(leaveType, empId, today.getYear())
                        .orElseThrow(() ->
                                new BalanceNotFoundException(empId, leaveType)
                        );

        double remainingPaid =
                paidBalance.getAllocatedDays() - paidBalance.getUsedDays();

        if (remainingPaid >= approvedDays) {
            approval.setApprovedPaidDays(approvedDays);
            approval.setApprovedUnpaidDays(0);
            paidBalance.setUsedDays(
                    paidBalance.getUsedDays() + approvedDays
            );
        } else if (remainingPaid > 0) {
            approval.setApprovedPaidDays(remainingPaid);
            approval.setApprovedUnpaidDays(approvedDays - remainingPaid);

            paidBalance.setUsedDays(
                    paidBalance.getUsedDays() + remainingPaid
            );

            EmployeeLeaveBalance unpaid =
                    repo.findByLeaveTypeAndEmployeeIdAndYear(
                            LeaveType.LWP, empId, today.getYear()
                    ).orElseThrow(() ->
                            new BalanceNotFoundException(empId, LeaveType.LWP)
                    );

            unpaid.setUsedDays(
                    unpaid.getUsedDays() + (approvedDays - remainingPaid)
            );

            repo.save(unpaid);
        } else {
            approval.setApprovedPaidDays(0);
            approval.setApprovedUnpaidDays(approvedDays);

            EmployeeLeaveBalance unpaid =
                    repo.findByLeaveTypeAndEmployeeIdAndYear(
                            LeaveType.LWP, empId, today.getYear()
                    ).orElseThrow(() ->
                            new BalanceNotFoundException(empId, LeaveType.LWP)
                    );

            unpaid.setUsedDays(unpaid.getUsedDays() + approvedDays);
            repo.save(unpaid);
        }

        repo.save(paidBalance);
    }

    @Transactional
    public void processLeaveDeductionDto(
            LeaveApprovalDto approval,
            LeaveRequestDto request,
            int year
    ) {
        double approvedDays = approval.getApprovedDays();
        LeaveType leaveType = request.getLeaveType();
        Long empId = request.getId();

        if (leaveType == LeaveType.LWP) {
            EmployeeLeaveBalance unpaid = repo.findByLeaveTypeAndEmployeeIdAndYear(LeaveType.LWP, empId, year).orElseThrow(() -> new BalanceNotFoundException(empId, LeaveType.LWP));
            double remainingUnpaid = unpaid.getRemainingDays();
            if (remainingUnpaid < approvedDays)
                throw new IllegalArgumentException("Insufficient unpaid leave balance");

            approval.setApprovedPaidDays(0.0);
            approval.setApprovedUnpaidDays(approvedDays);
            unpaid.setUsedDays(unpaid.getUsedDays() + approvedDays);
            repo.save(unpaid);
            return;
        }

        EmployeeLeaveBalance paidBalance =
                repo.findByLeaveTypeAndEmployeeIdAndYear(leaveType, empId, today.getYear())
                        .orElseThrow(() ->
                                new BalanceNotFoundException(empId, leaveType)
                        );

        double remainingPaid =
                paidBalance.getAllocatedDays() - paidBalance.getUsedDays();

        if (remainingPaid >= approvedDays) {
            approval.setApprovedPaidDays(approvedDays);
            approval.setApprovedUnpaidDays(0.0);
            paidBalance.setUsedDays(
                    paidBalance.getUsedDays() + approvedDays
            );
        } else if (remainingPaid > 0) {
            approval.setApprovedPaidDays(remainingPaid);
            approval.setApprovedUnpaidDays(approvedDays - remainingPaid);

            paidBalance.setUsedDays(
                    paidBalance.getUsedDays() + remainingPaid
            );

            EmployeeLeaveBalance unpaid =
                    repo.findByLeaveTypeAndEmployeeIdAndYear(
                            LeaveType.LWP, empId, today.getYear()
                    ).orElseThrow(() ->
                            new BalanceNotFoundException(empId, LeaveType.LWP)
                    );

            unpaid.setUsedDays(
                    unpaid.getUsedDays() + (approvedDays - remainingPaid)
            );

            repo.save(unpaid);
        } else {
            approval.setApprovedPaidDays(0.0);
            approval.setApprovedUnpaidDays(approvedDays);

            EmployeeLeaveBalance unpaid =
                    repo.findByLeaveTypeAndEmployeeIdAndYear(
                            LeaveType.LWP, empId, today.getYear()
                    ).orElseThrow(() ->
                            new BalanceNotFoundException(empId, LeaveType.LWP)
                    );

            unpaid.setUsedDays(unpaid.getUsedDays() + approvedDays);
            repo.save(unpaid);
        }

        repo.save(paidBalance);
    }
}
