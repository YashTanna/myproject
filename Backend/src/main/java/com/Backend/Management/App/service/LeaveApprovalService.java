//package com.Backend.Management.App.service;
//
//import com.Backend.Management.App.configurer.Mapper;
//import com.Backend.Management.App.dto.CreateLeaveApprovalDto;
//import com.Backend.Management.App.dto.LeaveApprovalDto;
//import com.Backend.Management.App.dto.MonthlyLeaveReportDto;
//import com.Backend.Management.App.exception.BadRequestException;
//import com.Backend.Management.App.exception.EmployeeNotFoundException;
//import com.Backend.Management.App.exception.LeaveRequestNotFoundException;
//import com.Backend.Management.App.model.*;
//import com.Backend.Management.App.repository.EmployeeLeaveBalanceRepository;
//import com.Backend.Management.App.repository.EmployeeRepository;
//import com.Backend.Management.App.repository.LeaveApprovalRepository;
//import com.Backend.Management.App.repository.LeaveRequestRepository;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.security.core.Authentication;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.temporal.ChronoUnit;
//import java.util.List;
//
//@Service
//@Slf4j
//public class LeaveApprovalService {
//
//    private final LeaveApprovalRepository repo;
//
//    private final LeaveRequestRepository lrepo;
//
//    private final EmployeeRepository erepo;
//
//    private final EmployeeLeaveBalanceService service;
//
//    public LeaveApprovalService(LeaveApprovalRepository repo, LeaveRequestRepository lrepo, EmployeeRepository erepo, EmployeeLeaveBalanceRepository repoBalance, EmployeeLeaveBalanceService service) {
//        this.repo = repo;
//        this.lrepo = lrepo;
//        this.erepo = erepo;
//        this.service = service;
//    }
//
//    @Transactional
//    public LeaveApprovalDto approveLeaveByHOD(CreateLeaveApprovalDto dto, Authentication auth) throws BadRequestException {
//
//        log.error("ENTERED approveByHOD");
//
//        LeaveRequest request = lrepo.findByLeaveRequestId(dto.getLeaveRequestId());
//        if (request == null) {
//            throw new LeaveRequestNotFoundException(dto.getLeaveRequestId());
//        }
//
//        if (request.getStatus() != LeaveStatus.HOD_PENDING) {
//            throw new BadRequestException("Only HOD pending request can be processed by HOD");
//        }
//
//        if (request.getLeaveDuration() == LeaveDuration.HALF) {
//            if (!dto.getApprovedFrom().isEqual(dto.getApprovedTo())) {
//                throw new BadRequestException("Half day leave must be approved for a single Date");
//            }
//        }
//
//        Employee approver = erepo.findByEmail(auth.getName())
//                .orElseThrow(() -> new EmployeeNotFoundException(auth.getName()));
//
//        if (!approver.hasRole(Role.HOD)) {
//            throw new BadRequestException("Only HOD can approve this request.");
//        }
//
//        System.out.println("Requested Employee : " + request.getEmployee().getDepartment());
//        System.out.println("Approval Employee : " + approver.getDepartment());
//        if (!approver.getDepartment().equals(request.getEmployee().getDepartment())) {
//            throw new BadRequestException("HOD from another department can not proceed the Leave Request.");
//        }
//
//    /* =========================
//       ✅ FIX: HANDLE REJECTION FIRST
//       ========================= */
//        if (dto.isRejected()) {
//
//            LeaveApproval approval = new LeaveApproval();
//            approval.setLeaveRequest(request);
//            approval.setApprover(approver);
//            approval.setApprovedAt(LocalDateTime.now());
//            approval.setRejected(true);
//            approval.setComment(dto.getComment());
//
//            request.setStatus(LeaveStatus.HOD_REJECTED);
//            approval.setResultingStatus(LeaveStatus.HOD_REJECTED);
//
//            request.addApproval(approval);
//            repo.save(approval);
//            lrepo.save(request);
//
//            return Mapper.LeaveApprovalToDto(approval);
//        }
//
//    /* =========================
//       APPROVAL FLOW (UNCHANGED)
//       ========================= */
//
//        if (request.getFromDate().isAfter(dto.getApprovedFrom()) ||
//                request.getToDate().isBefore(dto.getApprovedTo())) {
//            throw new BadRequestException("Approved dates must be within requested dates");
//        }
//
//        if (dto.getApprovedDays() < 0) {
//            throw new BadRequestException("Approved day must be greater than 0");
//        }
//
//        double approvedDays;
//
//        if (request.getLeaveDuration() == LeaveDuration.HALF) {
//            approvedDays = 0.5;
//        } else {
//            approvedDays = ChronoUnit.DAYS.between(dto.getApprovedFrom(), dto.getApprovedTo());
//        }
//
//        if (request.getLeaveDuration() == LeaveDuration.HALF) {
//            if (Double.compare(approvedDays, 0.5) != 0) {
//                throw new BadRequestException("Approved days must be 0.5 for half day leave.");
//            }
//        }
//
/// /        int approvedDays = (int) ChronoUnit.DAYS.between(dto.getApprovedFrom(), dto.getApprovedTo()) + 1;
//
//        dto.setApprovedDays(approvedDays);
//
//        LeaveApproval approval = new LeaveApproval();
//        approval.setLeaveRequest(request);
//        approval.setApprover(approver);
//        approval.setApprovedAt(LocalDateTime.now());
//        approval.setApprovedFrom(dto.getApprovedFrom());
//        approval.setApprovedTo(dto.getApprovedTo());
//        approval.setApprovedDays(approvedDays);
//        approval.setRejected(false);
//        approval.setComment(dto.getComment());
//
//        if (Double.compare(dto.getApprovedDays(), request.getRequestedDays()) == 0) {
//            request.setStatus(LeaveStatus.HOD_APPROVED);
//            approval.setResultingStatus(LeaveStatus.HOD_APPROVED);
//        } else {
//            request.setStatus(LeaveStatus.HOD_PARTIALLY_APPROVED);
//            approval.setResultingStatus(LeaveStatus.HOD_PARTIALLY_APPROVED);
//        }
//
//        request.addApproval(approval);
//        repo.save(approval);
//        lrepo.save(request);
//
//        return Mapper.LeaveApprovalToDto(approval);
//    }
//
//
//    @Transactional
//    public LeaveApprovalDto approveLeaveByHR(CreateLeaveApprovalDto dto, Authentication auth) throws BadRequestException {
//
//        LeaveRequest request = lrepo.findById(dto.getLeaveRequestId())
//                .orElseThrow(() -> new LeaveRequestNotFoundException(dto.getLeaveRequestId()));
//
//        if (request.getStatus() != LeaveStatus.HOD_APPROVED &&
//                request.getStatus() != LeaveStatus.HOD_PARTIALLY_APPROVED) {
//            throw new BadRequestException("Only HOD approved requests can be processed by HR");
//        }
//
//        if (request.getLeaveDuration() == LeaveDuration.HALF) {
//            if (Double.compare(dto.getApprovedDays(), request.getRequestedDays()) == 0) {
//                throw new BadRequestException("Invalid approved days for half day leave.");
//            }
//        }
//
//        Employee approver = erepo.findByEmail(auth.getName()).orElseThrow(() -> new EmployeeNotFoundException(auth.getName()));
//
//        if (!approver.hasRole(Role.HR)) {
//            throw new com.Backend.Management.App.exception.BadRequestException("Only HR can approve this request.");
//        }
//
//        LeaveApproval hodApproval = request.getApprovals()
//                .stream()
//                .filter(a -> a.getResultingStatus() == LeaveStatus.HOD_APPROVED ||
//                        a.getResultingStatus() == LeaveStatus.HOD_PARTIALLY_APPROVED)
//                .findFirst()
//                .orElseThrow(() -> new BadRequestException("HOD approval not found"));
//
//        double approvedDays = hodApproval.getApprovedDays();
//
//        LeaveApproval approval = new LeaveApproval();
//        approval.setLeaveRequest(request);
//        approval.setApprover(approver);
//        approval.setApprovedAt(LocalDateTime.now());
//        approval.setApprovedDays(approvedDays);
//        approval.setRejected(dto.isRejected());
//        approval.setComment(dto.getComment());
//        approval.setApprovedFrom(hodApproval.getApprovedFrom());
//        approval.setApprovedTo(hodApproval.getApprovedTo());
/// /    approval.setApprovedPaidDays();
//
//        LeaveStatus finalStatus;
//
//        if (dto.isRejected()) {
//            finalStatus = LeaveStatus.REJECTED;
//        } else if (hodApproval.getResultingStatus() == LeaveStatus.HOD_PARTIALLY_APPROVED) {
//            finalStatus = LeaveStatus.PARTIALLY_APPROVED;
//        } else {
//            finalStatus = LeaveStatus.APPROVED;
//        }
//
//        request.setStatus(finalStatus);
//        approval.setResultingStatus(finalStatus);
//        request.addApproval(approval);
//        repo.save(approval);
//
//        if (!dto.isRejected()) {
//            request.setApprovedDays(hodApproval.getApprovedDays());
//            try {
//                service.processLeaveDeduction(approval, request, LocalDate.now().getYear());
//            } catch (Exception e) {
//                e.printStackTrace();
//                throw e;
//            }
//        }
//
//
//        lrepo.save(request);
//
//        return Mapper.LeaveApprovalToDto(approval);
//    }
//
//    public List<MonthlyLeaveReportDto> getMonthlyReport(int month, int year) {
//        return repo.getMonthlyLeaveReport(month, year);
//    }
//
//}

package com.Backend.Management.App.service;

import com.Backend.Management.App.configurer.Mapper;
import com.Backend.Management.App.dto.CreateLeaveApprovalDto;
import com.Backend.Management.App.dto.LeaveApprovalDto;
import com.Backend.Management.App.dto.MonthlyLeaveReportDto;
import com.Backend.Management.App.exception.BadRequestException;
import com.Backend.Management.App.exception.EmployeeNotFoundException;
import com.Backend.Management.App.exception.LeaveRequestNotFoundException;
import com.Backend.Management.App.model.*;
import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.repository.LeaveApprovalRepository;
import com.Backend.Management.App.repository.LeaveRequestRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Slf4j
public class LeaveApprovalService {

    private final LeaveApprovalRepository repo;
    private final LeaveRequestRepository lrepo;
    private final EmployeeRepository erepo;
    private final EmployeeLeaveBalanceService balanceService;

    public LeaveApprovalService(
            LeaveApprovalRepository repo,
            LeaveRequestRepository lrepo,
            EmployeeRepository erepo,
            EmployeeLeaveBalanceService balanceService
    ) {
        this.repo = repo;
        this.lrepo = lrepo;
        this.erepo = erepo;
        this.balanceService = balanceService;
    }

    // =======================
    // APPROVE BY HOD
    // =======================

    @Transactional
    public LeaveApprovalDto approveLeaveByHOD(CreateLeaveApprovalDto dto, Authentication auth) {

        log.error("ENTERED approveByHOD");

        LeaveRequest request = lrepo.findByLeaveRequestId(dto.getLeaveRequestId());
        if (request == null) {
            throw new LeaveRequestNotFoundException(dto.getLeaveRequestId());
        }

        if (request.getStatus() != LeaveStatus.HOD_PENDING) {
            throw new BadRequestException("Only HOD pending request can be processed by HOD");
        }

        // HALF-DAY validation FIRST
        if (request.getLeaveDuration() == LeaveDuration.HALF) {
            if (!dto.getApprovedFrom().isEqual(dto.getApprovedTo())) {
                throw new BadRequestException("Half day leave must be approved for a single date");
            }
        }

        Employee approver = erepo.findByEmail(auth.getName())
                .orElseThrow(() -> new EmployeeNotFoundException(auth.getName()));

        if (!approver.hasRole(Role.HOD)) {
            throw new BadRequestException("Only HOD can approve this request.");
        }

        if (!approver.getDepartment().equals(request.getEmployee().getDepartment())) {
            throw new BadRequestException("HOD from another department can not proceed the Leave Request.");
        }

        // ---------- REJECTION ----------
        if (dto.isRejected()) {

            LeaveApproval approval = new LeaveApproval();
            approval.setLeaveRequest(request);
            approval.setApprover(approver);
            approval.setApprovedAt(LocalDateTime.now());
            approval.setRejected(true);
            approval.setComment(dto.getComment());

            request.setStatus(LeaveStatus.HOD_REJECTED);
            approval.setResultingStatus(LeaveStatus.HOD_REJECTED);

            request.addApproval(approval);
            repo.save(approval);
            lrepo.save(request);

            return Mapper.LeaveApprovalToDto(approval);
        }

        // ---------- DATE RANGE VALIDATION ----------
        if (request.getFromDate().isAfter(dto.getApprovedFrom()) ||
                request.getToDate().isBefore(dto.getApprovedTo())) {
            throw new BadRequestException("Approved dates must be within requested dates");
        }

        // ---------- APPROVED DAYS CALCULATION ----------
        double approvedDays;

        if (request.getLeaveDuration() == LeaveDuration.HALF) {
            approvedDays = 0.5;
        } else {
            approvedDays = ChronoUnit.DAYS
                    .between(dto.getApprovedFrom(), dto.getApprovedTo()) + 1;
        }

        LeaveApproval approval = new LeaveApproval();
        approval.setLeaveRequest(request);
        approval.setApprover(approver);
        approval.setApprovedAt(LocalDateTime.now());
        approval.setApprovedFrom(dto.getApprovedFrom());
        approval.setApprovedTo(dto.getApprovedTo());
        approval.setApprovedDays(approvedDays);
        approval.setRejected(false);
        approval.setComment(dto.getComment());

        if (Double.compare(approvedDays, request.getRequestedDays()) == 0) {
            request.setStatus(LeaveStatus.HOD_APPROVED);
            approval.setResultingStatus(LeaveStatus.HOD_APPROVED);
        } else {
            request.setStatus(LeaveStatus.HOD_PARTIALLY_APPROVED);
            approval.setResultingStatus(LeaveStatus.HOD_PARTIALLY_APPROVED);
        }

        request.addApproval(approval);
        repo.save(approval);
        lrepo.save(request);

        return Mapper.LeaveApprovalToDto(approval);
    }

    // =======================
    // APPROVE BY HR
    // =======================

    @Transactional
    public LeaveApprovalDto approveLeaveByHR(CreateLeaveApprovalDto dto, Authentication auth) {

        LeaveRequest request = lrepo.findById(dto.getLeaveRequestId())
                .orElseThrow(() -> new LeaveRequestNotFoundException(dto.getLeaveRequestId()));

        if (request.getStatus() != LeaveStatus.HOD_APPROVED &&
                request.getStatus() != LeaveStatus.HOD_PARTIALLY_APPROVED) {
            throw new BadRequestException("Only HOD approved requests can be processed by HR");
        }

        Employee approver = erepo.findByEmail(auth.getName())
                .orElseThrow(() -> new EmployeeNotFoundException(auth.getName()));

        if (!approver.hasRole(Role.HR)) {
            throw new BadRequestException("Only HR can approve this request.");
        }

        LeaveApproval hodApproval = request.getApprovals()
                .stream()
                .filter(a ->
                        a.getResultingStatus() == LeaveStatus.HOD_APPROVED ||
                                a.getResultingStatus() == LeaveStatus.HOD_PARTIALLY_APPROVED)
                .findFirst()
                .orElseThrow(() -> new BadRequestException("HOD approval not found"));

        // DEFENSIVE HALF-DAY CHECK
        if (request.getLeaveDuration() == LeaveDuration.HALF) {
            if (Double.compare(hodApproval.getApprovedDays(), 0.5) != 0) {
                throw new BadRequestException("Invalid approved days for half day leave.");
            }
        }

        double approvedDays = hodApproval.getApprovedDays();

        LeaveApproval approval = new LeaveApproval();
        approval.setLeaveRequest(request);
        approval.setApprover(approver);
        approval.setApprovedAt(LocalDateTime.now());
        approval.setApprovedDays(approvedDays);
        approval.setRejected(dto.isRejected());
        approval.setComment(dto.getComment());
        approval.setApprovedFrom(hodApproval.getApprovedFrom());
        approval.setApprovedTo(hodApproval.getApprovedTo());

        LeaveStatus finalStatus;

        if (dto.isRejected()) {
            finalStatus = LeaveStatus.REJECTED;
        } else if (hodApproval.getResultingStatus() == LeaveStatus.HOD_PARTIALLY_APPROVED) {
            finalStatus = LeaveStatus.PARTIALLY_APPROVED;
        } else {
            finalStatus = LeaveStatus.APPROVED;
        }

        request.setStatus(finalStatus);
        approval.setResultingStatus(finalStatus);
        request.addApproval(approval);
        repo.save(approval);

        if (!dto.isRejected()) {
            request.setApprovedDays(approvedDays);
            balanceService.processLeaveDeduction(
                    approval,
                    request,
                    LocalDate.now().getYear()
            );
        }

        lrepo.save(request);

        return Mapper.LeaveApprovalToDto(approval);
    }

    // =======================
    // REPORT
    // =======================

    public List<MonthlyLeaveReportDto> getMonthlyReport(int month, int year) {
        return repo.getMonthlyLeaveReport(month, year);
    }
}

