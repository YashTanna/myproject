package com.Backend.Management.App.service;

import com.Backend.Management.App.configurer.Mapper;
import com.Backend.Management.App.dto.*;
import com.Backend.Management.App.exception.EmployeeNotFoundException;
import com.Backend.Management.App.exception.LeaveRequestNotFoundException;
import com.Backend.Management.App.model.*;
import com.Backend.Management.App.repository.AttendanceOverrideRepository;
import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.repository.LeaveApprovalRepository;
import com.Backend.Management.App.repository.LeaveRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
import java.time.LocalDate;

@Service
public class AttendanceOverrideService {

    private final AttendanceOverrideRepository aoRepo;

    private final EmployeeRepository empRepo;

    private final LeaveRequestService service;

    private final LeaveApprovalService approvalService;

    private final EmployeeLeaveBalanceService balanceService;

    private final LeaveApprovalRepository leaveApprovalRepo;

    private final LeaveRequestRepository leaveRequestRepo;

    public AttendanceOverrideService(AttendanceOverrideRepository attendanceOverrideRepository, EmployeeRepository empRepo, LeaveRequestService service, LeaveApprovalService approvalService, EmployeeLeaveBalanceService balanceService, LeaveApprovalRepository leaveApprovalRepo, LeaveRequestRepository leaveRequestRepo) {
        this.aoRepo = attendanceOverrideRepository;
        this.empRepo = empRepo;
        this.service = service;
        this.approvalService = approvalService;
        this.balanceService = balanceService;
        this.leaveApprovalRepo = leaveApprovalRepo;
        this.leaveRequestRepo = leaveRequestRepo;
    }

    @Transactional
    public AttendanceOverrideDto create(AttendanceOverrideDto dto, Principal principal) throws EmployeeNotFoundException {
        Long approverId = empRepo.findEmployeeIdByEmail(principal.getName()).orElseThrow(() -> new EmployeeNotFoundException(principal.getName()));
        Employee emp = empRepo.findById(dto.getEmpId()).orElseThrow(() -> new EmployeeNotFoundException(dto.getEmpId()));
        CreateLeaveRequestDto lDto = new CreateLeaveRequestDto();
        lDto.setLeaveDuration(dto.getLeaveDuration());
        lDto.setReason(dto.getReason());
        lDto.setLeaveType(LeaveType.LWP);
        lDto.setLeaveStatus(LeaveStatus.MARKED);
        lDto.setToDate(dto.getDate());
        lDto.setFromDate(dto.getDate());

        LeaveRequestDto leaveRequest = service.createLeaveRequest(dto.getEmpId(), lDto);

        CreateLeaveApprovalDto approvalDto = new CreateLeaveApprovalDto();
        approvalDto.setApproverId(approverId);
        approvalDto.setLeaveRequestId(leaveRequest.getId());
        approvalDto.setApprovedFrom(leaveRequest.getFromDate());
        approvalDto.setApprovedTo(leaveRequest.getToDate());
        approvalDto.setApprovedDays(leaveRequest.getRequestedDays());
        approvalDto.setRejected(false);
        approvalDto.setComment(dto.getReason());

        LeaveApprovalDto leaveApprovalDto = approvalService.createLeaveApproval(approvalDto);

        LeaveApproval approval = leaveApprovalRepo.findById(leaveApprovalDto.getId()).orElseThrow(() -> new EmployeeNotFoundException(leaveApprovalDto.getId()));

        LeaveRequest request = leaveRequestRepo.findById(leaveRequest.getId()).orElseThrow(() -> new LeaveRequestNotFoundException(leaveRequest.getId()));

        balanceService.processLeaveDeduction(approval, request, LocalDate.now().getYear());

        AttendanceOverride saved = aoRepo.save(Mapper.AttendanceOverrideDtoToModal(dto, emp));
        return Mapper.AttendanceOverrideModalToDto(saved);
    }
}
