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
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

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
    private final EmailService emailService;

    public LeaveApprovalService(
            LeaveApprovalRepository repo,
            LeaveRequestRepository lrepo,
            EmployeeRepository erepo,
            EmployeeLeaveBalanceService balanceService, EmailService emailService
    ) {
        this.repo = repo;
        this.lrepo = lrepo;
        this.erepo = erepo;
        this.balanceService = balanceService;
        this.emailService = emailService;
    }

    // =======================
    // APPROVE BY HOD
    // =======================

    /*
     * It is used when HR explicitly mark employees leave
     * */
    public LeaveApprovalDto createLeaveApproval(CreateLeaveApprovalDto dto) {
        LeaveApproval approval = new LeaveApproval();
        Employee employee = erepo.findById(dto.getApproverId()).orElseThrow(() -> new EmployeeNotFoundException(dto.getApproverId()));
        approval.setApprover(employee);
        LeaveRequest leaveRequest = lrepo.findById(dto.getLeaveRequestId()).orElseThrow(() -> new LeaveRequestNotFoundException(dto.getLeaveRequestId()));
        approval.setLeaveRequest(leaveRequest);
        approval.setApprovedFrom(dto.getApprovedFrom());
        approval.setApprovedTo(dto.getApprovedTo());
        approval.setApprovedDays(dto.getApprovedDays());
        approval.setRejected(dto.isRejected());
        approval.setComment(dto.getComment());
        approval.setApprovedPaidDays(0);
        approval.setApprovedUnpaidDays(1);
        approval.setResultingStatus(LeaveStatus.MARKED);
        LeaveApproval saved = repo.save(approval);
        return Mapper.LeaveApprovalToDto(saved);
    }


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

        Employee employee = request.getEmployee();
        String employeeEmail = employee.getEmail();
        String employeeName = employee.getFirstName() + " " + employee.getLastName();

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

            System.out.println("Before calling mail");

            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    String subject = "Leave Request Update – Approved by HOD";

                    emailService.sendEmail(employeeEmail, subject, sendHODRejectionEmail(employeeName, request, dto));
                }
            });

            System.out.println("After calling mail");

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

        String subject = "Leave Request Approved – Action Required";

        emailService.sendEmail(employeeEmail, subject, sendHODApprovalEmail(employeeName, request, dto, approvedDays));

        return Mapper.LeaveApprovalToDto(approval);
    }

    private String sendHODApprovalEmail(String employeeName, LeaveRequest request, CreateLeaveApprovalDto dto, double approvedDays) {
        return
                "<html>" +
                        "<head>" +
                        "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                        "<style>" +
                        "* { margin: 0; padding: 0; box-sizing: border-box; }" +
                        "body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Arial, sans-serif; color: #333; line-height: 1.5; background: #f5f5f5; -webkit-font-smoothing: antialiased; }" +
                        ".container { max-width: 100%; margin: 0 auto; background: #f5f5f5; }" +
                        ".email-wrapper { max-width: 600px; margin: 0 auto; background: white; }" +
                        ".header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 24px 16px; text-align: center; }" +
                        ".header h2 { font-size: 20px; font-weight: 600; margin: 0; }" +
                        ".content { padding: 20px 16px; }" +
                        ".greeting { font-size: 16px; margin-bottom: 12px; }" +
                        ".message { font-size: 15px; color: #555; margin-bottom: 16px; line-height: 1.6; }" +
                        ".status-badge { display: inline-block; background: #10b981; color: white; padding: 10px 20px; border-radius: 25px; font-weight: 600; font-size: 14px; margin: 16px 0; }" +
                        ".section { background: #f8f9fa; border-radius: 8px; padding: 16px; margin: 16px 0; }" +
                        ".section-title { font-size: 15px; font-weight: 600; color: #667eea; margin-bottom: 12px; display: flex; align-items: center; gap: 6px; }" +
                        ".detail-item { padding: 10px 0; border-bottom: 1px solid #e9ecef; font-size: 14px; }" +
                        ".detail-item:last-child { border-bottom: none; }" +
                        ".detail-label { font-weight: 600; color: #666; display: block; margin-bottom: 4px; font-size: 13px; }" +
                        ".detail-value { color: #212529; font-size: 15px; }" +
                        ".comment-section { background: #fff3cd; border-radius: 8px; padding: 16px; margin: 16px 0; border-left: 4px solid #ffc107; }" +
                        ".comment-title { font-weight: 600; color: #856404; margin-bottom: 8px; font-size: 14px; }" +
                        ".comment-text { color: #664d03; font-size: 14px; line-height: 1.5; }" +
                        ".info-banner { background: #d1ecf1; border-radius: 8px; padding: 16px; margin: 16px 0; border-left: 4px solid #0dcaf0; }" +
                        ".info-banner strong { color: #055160; font-size: 15px; display: block; margin-bottom: 6px; }" +
                        ".info-banner p { color: #055160; font-size: 14px; margin: 0; line-height: 1.5; }" +
                        ".footer-note { font-size: 14px; color: #666; margin-top: 20px; line-height: 1.6; }" +
                        ".footer { background: #f8f9fa; padding: 20px 16px; text-align: center; border-top: 1px solid #e0e0e0; }" +
                        ".footer-text { font-size: 14px; font-weight: 600; color: #333; margin-bottom: 8px; }" +
                        ".footer-disclaimer { font-size: 12px; color: #999; margin-top: 12px; }" +

                        "@media only screen and (max-width: 480px) {" +
                        ".header h2 { font-size: 18px; }" +
                        ".status-badge { padding: 8px 16px; font-size: 13px; }" +
                        ".section { padding: 12px; }" +
                        ".detail-item { padding: 8px 0; }" +
                        "}" +
                        "</style>" +
                        "</head>" +
                        "<body>" +
                        "<div class='container'>" +
                        "<div class='email-wrapper'>" +

                        "<div class='header'>" +
                        "<h2>Leave Request Update</h2>" +
                        "</div>" +

                        "<div class='content'>" +
                        "<p class='greeting'>Hi <strong>" + employeeName + "</strong>,</p>" +

                        "<p class='message'>Your leave request has been reviewed and approved by your HOD.</p>" +

                        "<div style='text-align: center;'>" +
                        "<span class='status-badge'>✓ APPROVED BY HOD</span>" +
                        "</div>" +

                        "<div class='section'>" +
                        "<div class='section-title'>📋 Leave Details</div>" +

                        "<div class='detail-item'>" +
                        "<div class='detail-label'>Leave Type</div>" +
                        "<div class='detail-value'>" + request.getLeaveType() + "</div>" +
                        "</div>" +

                        "<div class='detail-item'>" +
                        "<div class='detail-label'>Leave Duration</div>" +
                        "<div class='detail-value'>" + request.getLeaveDuration() + "</div>" +
                        "</div>" +

                        "<div class='detail-item'>" +
                        "<div class='detail-label'>Requested Dates</div>" +
                        "<div class='detail-value'>" + request.getFromDate() + " to " + request.getToDate() + "</div>" +
                        "</div>" +

                        "<div class='detail-item'>" +
                        "<div class='detail-label'>Approved Dates</div>" +
                        "<div class='detail-value'>" + dto.getApprovedFrom() + " to " + dto.getApprovedTo() + "</div>" +
                        "</div>" +

                        "<div class='detail-item'>" +
                        "<div class='detail-label'>Approved Days</div>" +
                        "<div class='detail-value'>" + approvedDays + " day(s)</div>" +
                        "</div>" +
                        "</div>" +

                        (dto.getComment() != null && !dto.getComment().trim().isEmpty()
                                ? "<div class='comment-section'>" +
                                "<div class='comment-title'>💬 Comment from HOD</div>" +
                                "<div class='comment-text'>" + dto.getComment() + "</div>" +
                                "</div>"
                                : "") +

                        "<div class='info-banner'>" +
                        "<strong>⏭️ Next Step</strong>" +
                        "<p>Your request has been forwarded to the HR department for final approval. You will be notified once HR reviews your request.</p>" +
                        "</div>" +

                        "<p class='footer-note'>If you have any questions regarding this leave request, please contact your HOD or HR department.</p>" +

                        "</div>" +

                        "<div class='footer'>" +
                        "<div class='footer-text'>HRMS Team</div>" +
                        "<div class='footer-disclaimer'>This is an automated message. Please do not reply to this email.</div>" +
                        "</div>" +

                        "</div>" +
                        "</div>" +
                        "</body>" +
                        "</html>";
    }

    private String sendHODRejectionEmail(String employeeName, LeaveRequest request, CreateLeaveApprovalDto dto) {
        return "<html>" +
                "<head>" +
                "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                "<style>" +
                "* { margin: 0; padding: 0; box-sizing: border-box; }" +
                "body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Arial, sans-serif; color: #333; line-height: 1.5; background: #f5f5f5; -webkit-font-smoothing: antialiased; }" +
                ".container { max-width: 100%; margin: 0 auto; background: #f5f5f5; }" +
                ".email-wrapper { max-width: 600px; margin: 0 auto; background: white; }" +
                ".header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 24px 16px; text-align: center; }" +
                ".header h2 { font-size: 20px; font-weight: 600; margin: 0; }" +
                ".content { padding: 20px 16px; }" +
                ".greeting { font-size: 16px; margin-bottom: 12px; }" +
                ".message { font-size: 15px; color: #555; margin-bottom: 16px; line-height: 1.6; }" +
                ".status-badge { display: inline-block; background: #dc3545; color: white; padding: 10px 20px; border-radius: 25px; font-weight: 600; font-size: 14px; margin: 16px 0; }" +
                ".section { background: #f8f9fa; border-radius: 8px; padding: 16px; margin: 16px 0; }" +
                ".section-title { font-size: 15px; font-weight: 600; color: #667eea; margin-bottom: 12px; display: flex; align-items: center; gap: 6px; }" +
                ".detail-item { padding: 10px 0; border-bottom: 1px solid #e9ecef; font-size: 14px; }" +
                ".detail-item:last-child { border-bottom: none; }" +
                ".detail-label { font-weight: 600; color: #666; display: block; margin-bottom: 4px; font-size: 13px; }" +
                ".detail-value { color: #212529; font-size: 15px; }" +
                ".reason-section { background: #f8d7da; border-radius: 8px; padding: 16px; margin: 16px 0; border-left: 4px solid #dc3545; }" +
                ".reason-title { font-weight: 600; color: #842029; margin-bottom: 8px; font-size: 14px; }" +
                ".reason-text { color: #58151c; font-size: 14px; font-style: italic; background: white; padding: 12px; border-radius: 6px; line-height: 1.5; }" +
                ".info-banner { background: #cfe2ff; border-radius: 8px; padding: 16px; margin: 16px 0; border-left: 4px solid #0d6efd; }" +
                ".info-banner strong { color: #084298; font-size: 15px; display: block; margin-bottom: 6px; }" +
                ".info-banner p { color: #084298; font-size: 14px; margin: 0; line-height: 1.5; }" +
                ".footer-note { font-size: 14px; color: #666; margin-top: 20px; line-height: 1.6; }" +
                ".footer { background: #f8f9fa; padding: 20px 16px; text-align: center; border-top: 1px solid #e0e0e0; }" +
                ".footer-text { font-size: 14px; font-weight: 600; color: #333; margin-bottom: 8px; }" +
                ".footer-disclaimer { font-size: 12px; color: #999; margin-top: 12px; }" +

                "@media only screen and (max-width: 480px) {" +
                ".header h2 { font-size: 18px; }" +
                ".status-badge { padding: 8px 16px; font-size: 13px; }" +
                ".section { padding: 12px; }" +
                ".detail-item { padding: 8px 0; }" +
                "}" +
                "</style>" +
                "</head>" +
                "<body>" +
                "<div class='container'>" +
                "<div class='email-wrapper'>" +

                "<div class='header'>" +
                "<h2>Leave Request Update</h2>" +
                "</div>" +

                "<div class='content'>" +
                "<p class='greeting'>Hi <strong>" + employeeName + "</strong>,</p>" +

                "<p class='message'>We regret to inform you that your leave request has not been approved by your HOD.</p>" +

                "<div style='text-align: center;'>" +
                "<span class='status-badge'>✕ NOT APPROVED</span>" +
                "</div>" +

                "<div class='section'>" +
                "<div class='section-title'>📋 Leave Request Details</div>" +

                "<div class='detail-item'>" +
                "<div class='detail-label'>Leave Type</div>" +
                "<div class='detail-value'>" + request.getLeaveType() + "</div>" +
                "</div>" +

                "<div class='detail-item'>" +
                "<div class='detail-label'>Requested Dates</div>" +
                "<div class='detail-value'>" + request.getFromDate() + " to " + request.getToDate() + "</div>" +
                "</div>" +

                "<div class='detail-item'>" +
                "<div class='detail-label'>Leave Duration</div>" +
                "<div class='detail-value'>" + request.getLeaveDuration() + "</div>" +
                "</div>" +
                "</div>" +

                (dto.getComment() != null && !dto.getComment().trim().isEmpty()
                        ? "<div class='reason-section'>" +
                        "<div class='reason-title'>📝 Reason for Rejection</div>" +
                        "<div class='reason-text'>\"" + dto.getComment() + "\"</div>" +
                        "</div>"
                        : "") +

                "<div class='info-banner'>" +
                "<strong>ℹ️ Need Clarification?</strong>" +
                "<p>If you would like to discuss this decision or need further clarification, please reach out to your HOD directly.</p>" +
                "</div>" +

                "<p class='footer-note'>You may submit a new leave request if needed through the HRMS portal.</p>" +

                "</div>" +

                "<div class='footer'>" +
                "<div class='footer-text'>HRMS Team</div>" +
                "<div class='footer-disclaimer'>This is an automated message. Please do not reply to this email.</div>" +
                "</div>" +

                "</div>" +
                "</div>" +
                "</body>" +
                "</html>";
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

        String employeeEmail = request.getEmployee().getEmail();
        String employeeName = request.getEmployee().getFirstName() + " " + request.getEmployee().getLastName();

        if (dto.isRejected()) {
            sendHRRejectionEmail(employeeEmail, employeeName, request, dto);
        } else {
            sendHRApprovalEmail(employeeEmail, employeeName, request, dto, approval, approvedDays);
        }

        return Mapper.LeaveApprovalToDto(approval);
    }

    private void sendHRApprovalEmail(String employeeEmail, String employeeName, LeaveRequest request, CreateLeaveApprovalDto dto, LeaveApproval approval, double approvedDays) {
        String subject = "Leave Request Approved – Confirmed by HR";

        String text =
                "<html>" +
                        "<head>" +
                        "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                        "<style>" +
                        "* { margin: 0; padding: 0; box-sizing: border-box; }" +
                        "body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Arial, sans-serif; color: #333; line-height: 1.5; background: #f5f5f5; -webkit-font-smoothing: antialiased; }" +
                        ".container { max-width: 100%; margin: 0 auto; background: #f5f5f5; }" +
                        ".email-wrapper { max-width: 600px; margin: 0 auto; background: white; }" +
                        ".header { background: linear-gradient(135deg, #10b981 0%, #059669 100%); color: white; padding: 24px 16px; text-align: center; }" +
                        ".header h2 { font-size: 20px; font-weight: 600; margin: 0; }" +
                        ".content { padding: 20px 16px; }" +
                        ".greeting { font-size: 16px; margin-bottom: 12px; }" +
                        ".message { font-size: 15px; color: #555; margin-bottom: 16px; line-height: 1.6; }" +
                        ".status-badge { display: inline-block; background: #10b981; color: white; padding: 10px 20px; border-radius: 25px; font-weight: 600; font-size: 14px; margin: 16px 0; }" +
                        ".section { background: #f8f9fa; border-radius: 8px; padding: 16px; margin: 16px 0; }" +
                        ".section-title { font-size: 15px; font-weight: 600; color: #10b981; margin-bottom: 12px; display: flex; align-items: center; gap: 6px; }" +
                        ".detail-item { padding: 10px 0; border-bottom: 1px solid #e9ecef; font-size: 14px; }" +
                        ".detail-item:last-child { border-bottom: none; }" +
                        ".detail-label { font-weight: 600; color: #666; display: block; margin-bottom: 4px; font-size: 13px; }" +
                        ".detail-value { color: #212529; font-size: 15px; }" +
                        ".comment-section { background: #d1fae5; border-radius: 8px; padding: 16px; margin: 16px 0; border-left: 4px solid #10b981; }" +
                        ".comment-title { font-weight: 600; color: #065f46; margin-bottom: 8px; font-size: 14px; }" +
                        ".comment-text { color: #047857; font-size: 14px; line-height: 1.5; }" +
                        ".success-banner { background: #d1fae5; border-radius: 8px; padding: 16px; margin: 16px 0; border-left: 4px solid #10b981; }" +
                        ".success-banner strong { color: #065f46; font-size: 15px; display: block; margin-bottom: 6px; }" +
                        ".success-banner p { color: #047857; font-size: 14px; margin: 0; line-height: 1.5; }" +
                        ".footer-note { font-size: 14px; color: #666; margin-top: 20px; line-height: 1.6; }" +
                        ".footer { background: #f8f9fa; padding: 20px 16px; text-align: center; border-top: 1px solid #e0e0e0; }" +
                        ".footer-text { font-size: 14px; font-weight: 600; color: #333; margin-bottom: 8px; }" +
                        ".footer-disclaimer { font-size: 12px; color: #999; margin-top: 12px; }" +

                        "@media only screen and (max-width: 480px) {" +
                        ".header h2 { font-size: 18px; }" +
                        ".status-badge { padding: 8px 16px; font-size: 13px; }" +
                        ".section { padding: 12px; }" +
                        ".detail-item { padding: 8px 0; }" +
                        "}" +
                        "</style>" +
                        "</head>" +
                        "<body>" +
                        "<div class='container'>" +
                        "<div class='email-wrapper'>" +

                        "<div class='header'>" +
                        "<h2>✓ Leave Approved</h2>" +
                        "</div>" +

                        "<div class='content'>" +
                        "<p class='greeting'>Hi <strong>" + employeeName + "</strong>,</p>" +

                        "<p class='message'>Great news! Your leave request has been approved by HR and is now confirmed.</p>" +

                        "<div style='text-align: center;'>" +
                        "<span class='status-badge'>✓ APPROVED</span>" +
                        "</div>" +

                        "<div class='section'>" +
                        "<div class='section-title'>📋 Approved Leave Details</div>" +

                        "<div class='detail-item'>" +
                        "<div class='detail-label'>Leave Type</div>" +
                        "<div class='detail-value'>" + request.getLeaveType() + "</div>" +
                        "</div>" +

                        "<div class='detail-item'>" +
                        "<div class='detail-label'>Leave Duration</div>" +
                        "<div class='detail-value'>" + request.getLeaveDuration() + "</div>" +
                        "</div>" +

                        "<div class='detail-item'>" +
                        "<div class='detail-label'>Approved Dates</div>" +
                        "<div class='detail-value'>" + approval.getApprovedFrom() + " to " + approval.getApprovedTo() + "</div>" +
                        "</div>" +

                        "<div class='detail-item'>" +
                        "<div class='detail-label'>Approved Days</div>" +
                        "<div class='detail-value'>" + approvedDays + " day(s)</div>" +
                        "</div>" +

                        "<div class='detail-item'>" +
                        "<div class='detail-label'>Status</div>" +
                        "<div class='detail-value'>" + approval.getResultingStatus() + "</div>" +
                        "</div>" +
                        "</div>" +

                        (dto.getComment() != null && !dto.getComment().trim().isEmpty()
                                ? "<div class='comment-section'>" +
                                "<div class='comment-title'>💬 Comment from HR</div>" +
                                "<div class='comment-text'>" + dto.getComment() + "</div>" +
                                "</div>"
                                : "") +

                        "<div class='success-banner'>" +
                        "<strong>🎉 Your leave is confirmed!</strong>" +
                        "<p>Your leave balance has been updated accordingly. You can now plan your time off with confidence.</p>" +
                        "</div>" +

                        "<p class='footer-note'>Please ensure proper handover of your responsibilities before your leave begins. If you have any questions, feel free to contact HR.</p>" +

                        "</div>" +

                        "<div class='footer'>" +
                        "<div class='footer-text'>HRMS Team</div>" +
                        "<div class='footer-disclaimer'>This is an automated message. Please do not reply to this email.</div>" +
                        "</div>" +

                        "</div>" +
                        "</div>" +
                        "</body>" +
                        "</html>";

        emailService.sendEmail(employeeEmail, subject, text);
    }

    private void sendHRRejectionEmail(String employeeEmail, String employeeName, LeaveRequest request, CreateLeaveApprovalDto dto) {
        String subject = "Leave Request Update – Not Approved by HR";

        String text =
                "<html>" +
                        "<head>" +
                        "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                        "<style>" +
                        "* { margin: 0; padding: 0; box-sizing: border-box; }" +
                        "body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Arial, sans-serif; color: #333; line-height: 1.5; background: #f5f5f5; -webkit-font-smoothing: antialiased; }" +
                        ".container { max-width: 100%; margin: 0 auto; background: #f5f5f5; }" +
                        ".email-wrapper { max-width: 600px; margin: 0 auto; background: white; }" +
                        ".header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 24px 16px; text-align: center; }" +
                        ".header h2 { font-size: 20px; font-weight: 600; margin: 0; }" +
                        ".content { padding: 20px 16px; }" +
                        ".greeting { font-size: 16px; margin-bottom: 12px; }" +
                        ".message { font-size: 15px; color: #555; margin-bottom: 16px; line-height: 1.6; }" +
                        ".status-badge { display: inline-block; background: #dc3545; color: white; padding: 10px 20px; border-radius: 25px; font-weight: 600; font-size: 14px; margin: 16px 0; }" +
                        ".section { background: #f8f9fa; border-radius: 8px; padding: 16px; margin: 16px 0; }" +
                        ".section-title { font-size: 15px; font-weight: 600; color: #667eea; margin-bottom: 12px; display: flex; align-items: center; gap: 6px; }" +
                        ".detail-item { padding: 10px 0; border-bottom: 1px solid #e9ecef; font-size: 14px; }" +
                        ".detail-item:last-child { border-bottom: none; }" +
                        ".detail-label { font-weight: 600; color: #666; display: block; margin-bottom: 4px; font-size: 13px; }" +
                        ".detail-value { color: #212529; font-size: 15px; }" +
                        ".reason-section { background: #f8d7da; border-radius: 8px; padding: 16px; margin: 16px 0; border-left: 4px solid #dc3545; }" +
                        ".reason-title { font-weight: 600; color: #842029; margin-bottom: 8px; font-size: 14px; }" +
                        ".reason-text { color: #58151c; font-size: 14px; font-style: italic; background: white; padding: 12px; border-radius: 6px; line-height: 1.5; }" +
                        ".info-banner { background: #cfe2ff; border-radius: 8px; padding: 16px; margin: 16px 0; border-left: 4px solid #0d6efd; }" +
                        ".info-banner strong { color: #084298; font-size: 15px; display: block; margin-bottom: 6px; }" +
                        ".info-banner p { color: #084298; font-size: 14px; margin: 0; line-height: 1.5; }" +
                        ".footer-note { font-size: 14px; color: #666; margin-top: 20px; line-height: 1.6; }" +
                        ".footer { background: #f8f9fa; padding: 20px 16px; text-align: center; border-top: 1px solid #e0e0e0; }" +
                        ".footer-text { font-size: 14px; font-weight: 600; color: #333; margin-bottom: 8px; }" +
                        ".footer-disclaimer { font-size: 12px; color: #999; margin-top: 12px; }" +

                        "@media only screen and (max-width: 480px) {" +
                        ".header h2 { font-size: 18px; }" +
                        ".status-badge { padding: 8px 16px; font-size: 13px; }" +
                        ".section { padding: 12px; }" +
                        ".detail-item { padding: 8px 0; }" +
                        "}" +
                        "</style>" +
                        "</head>" +
                        "<body>" +
                        "<div class='container'>" +
                        "<div class='email-wrapper'>" +

                        "<div class='header'>" +
                        "<h2>Leave Request Update</h2>" +
                        "</div>" +

                        "<div class='content'>" +
                        "<p class='greeting'>Hi <strong>" + employeeName + "</strong>,</p>" +

                        "<p class='message'>We regret to inform you that your leave request has not been approved by HR after review.</p>" +

                        "<div style='text-align: center;'>" +
                        "<span class='status-badge'>✕ NOT APPROVED</span>" +
                        "</div>" +

                        "<div class='section'>" +
                        "<div class='section-title'>📋 Leave Request Details</div>" +

                        "<div class='detail-item'>" +
                        "<div class='detail-label'>Leave Type</div>" +
                        "<div class='detail-value'>" + request.getLeaveType() + "</div>" +
                        "</div>" +

                        "<div class='detail-item'>" +
                        "<div class='detail-label'>Requested Dates</div>" +
                        "<div class='detail-value'>" + request.getFromDate() + " to " + request.getToDate() + "</div>" +
                        "</div>" +

                        "<div class='detail-item'>" +
                        "<div class='detail-label'>Leave Duration</div>" +
                        "<div class='detail-value'>" + request.getLeaveDuration() + "</div>" +
                        "</div>" +
                        "</div>" +

                        (dto.getComment() != null && !dto.getComment().trim().isEmpty()
                                ? "<div class='reason-section'>" +
                                "<div class='reason-title'>📝 Reason for Rejection</div>" +
                                "<div class='reason-text'>\"" + dto.getComment() + "\"</div>" +
                                "</div>"
                                : "") +

                        "<div class='info-banner'>" +
                        "<strong>ℹ️ Need Clarification?</strong>" +
                        "<p>If you would like to discuss this decision or need further clarification, please reach out to the HR department.</p>" +
                        "</div>" +

                        "<p class='footer-note'>You may submit a new leave request if needed through the HRMS portal. Please ensure you review the company's leave policy and consider the feedback provided.</p>" +

                        "</div>" +

                        "<div class='footer'>" +
                        "<div class='footer-text'>HRMS Team</div>" +
                        "<div class='footer-disclaimer'>This is an automated message. Please do not reply to this email.</div>" +
                        "</div>" +

                        "</div>" +
                        "</div>" +
                        "</body>" +
                        "</html>";

        emailService.sendEmail(employeeEmail, subject, text);
    }

    // =======================
    // REPORT
    // =======================

    public List<MonthlyLeaveReportDto> getMonthlyReport(int month, int year) {
        return repo.getMonthlyLeaveReport(month, year);
    }
}

