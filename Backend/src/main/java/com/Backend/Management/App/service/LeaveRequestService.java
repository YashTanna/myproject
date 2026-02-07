package com.Backend.Management.App.service;

import com.Backend.Management.App.configurer.Mapper;
import com.Backend.Management.App.dto.CreateLeaveRequestDto;
import com.Backend.Management.App.dto.LeaveApprovalDto;
import com.Backend.Management.App.dto.LeaveRequestDto;
import com.Backend.Management.App.exception.*;
import com.Backend.Management.App.model.*;
import com.Backend.Management.App.repository.EmployeeLeaveBalanceRepository;
import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.repository.LeaveApprovalRepository;
import com.Backend.Management.App.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.AccessDeniedException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaveRequestService {

    private final LeaveRequestRepository repo;

    private final EmployeeRepository empRepo;

    private final EmployeeLeaveBalanceRepository balanceRepo;

    private final LeaveApprovalRepository approvalRepo;

    @Transactional
    public LeaveRequestDto createLeaveRequest(Long empId, CreateLeaveRequestDto leaveDto) {

        // 1. Basic validations
        if (leaveDto.getFromDate() == null || leaveDto.getToDate() == null) {
            throw new BusinessException("Dates cannot be null.");
        }

        if (leaveDto.getLeaveDuration() == null) {
            throw new BusinessException("Leave duration is required.");
        }

        LocalDate today = LocalDate.now();

        if (leaveDto.getFromDate().isBefore(today) && leaveDto.getLeaveStatus() != LeaveStatus.MARKED) {
            throw new BusinessException("Cannot create leave for past dates.");
        }

        // 2. Duration-specific date validation
        if (leaveDto.getLeaveDuration() == LeaveDuration.HALF) {
            if (!leaveDto.getFromDate().isEqual(leaveDto.getToDate())) {
                throw new BusinessException("Half-day leave must be for a single day.");
            }
        } else { // FULL
            if (leaveDto.getFromDate().isAfter(leaveDto.getToDate())) {
                throw new BusinessException("Invalid leave start or end date.");
            }
        }

        // 3. Overlap check
        List<LeaveRequest> overlapLeaves =
                repo.findOverlappingLeaves(empId, leaveDto.getFromDate(), leaveDto.getToDate());

        if (!overlapLeaves.isEmpty()) {
            throw new BusinessException("You already have leave overlapping with this period.");
        }

        // 4. Fetch leave balance
        EmployeeLeaveBalance balance =
                balanceRepo.findByLeaveTypeAndEmployeeIdAndYear(
                        leaveDto.getLeaveType(), empId, today.getYear()
                ).orElseThrow(() ->
                        new BusinessException("No leave balance record found for " + leaveDto.getLeaveType())
                );

        // 5. Calculate requested days
        double requestedDays;
        if (leaveDto.getLeaveDuration() == LeaveDuration.HALF) {
            requestedDays = 0.5;
        } else {
            requestedDays =
                    ChronoUnit.DAYS.between(leaveDto.getFromDate(), leaveDto.getToDate()) + 1;
        }

        // 6. Balance check

        // 7. Fetch employee
        Employee emp = empRepo.findById(empId)
                .orElseThrow(() ->
                        new BusinessException("Employee not found with ID: " + empId)
                );

        // 8. Persist leave request
        LeaveRequest req = new LeaveRequest();
        req.setEmployee(emp);
        req.setLeaveType(leaveDto.getLeaveType());
        req.setFromDate(leaveDto.getFromDate());
        req.setToDate(leaveDto.getToDate());
        req.setLeaveDuration(leaveDto.getLeaveDuration());
        req.setReason(leaveDto.getReason());
        req.setRequestedDays(requestedDays);
        req.setRequestedAt(LocalDateTime.now());
        req.setStatus(leaveDto.getLeaveStatus());

        LeaveRequest savedReq = repo.save(req);

        return Mapper.leaveRequestToDto(savedReq);
    }


    public List<LeaveRequestDto> getAllLeaveRequest(Long empId) {
        return repo.findLeaveWithApprovals(empId).stream().map(Mapper::leaveRequestToDto).toList();
    }

    @Transactional
    public LeaveRequestDto cancelLeave(Long id) throws BadRequestException {
        LeaveRequest request = repo.findById(id).orElseThrow(() -> new LeaveRequestNotFoundException(id));

        LocalDate today = LocalDate.now();

        if (!request.getFromDate().isAfter(today)) {
            throw new BusinessException("You can only cancel future leaves.");
        }

        List<LeaveApproval> approvalList = request.getApprovals();

        if (approvalList.isEmpty() || request.getStatus() == LeaveStatus.HOD_APPROVED || request.getStatus() == LeaveStatus.HOD_PARTIALLY_APPROVED) {
            request.setStatus(LeaveStatus.CANCELLED);
            repo.save(request);
            return Mapper.leaveRequestToDto(request);
        }

        LeaveApproval approval = approvalList.get(approvalList.size() - 1);

        Long empId = request.getEmployee().getId();
        LeaveType type = request.getLeaveType();

        EmployeeLeaveBalance balance = balanceRepo.findByLeaveTypeAndEmployeeIdAndYear(type, empId, 2026).orElseThrow(() -> new BalanceNotFoundException(empId, type));

        if (request.getLeaveType() == LeaveType.LWP) {
            balance.setUsedDays(balance.getUsedDays() - approval.getApprovedDays());
        } else {
            if (approval.getApprovedUnpaidDays() == 0) {
                balance.setUsedDays(balance.getUsedDays() - approval.getApprovedDays());
            } else {
                balance.setUsedDays(balance.getUsedDays() - approval.getApprovedPaidDays());
                EmployeeLeaveBalance balanceUnpaid = balanceRepo.findByLeaveTypeAndEmployeeIdAndYear(LeaveType.LWP, empId, 2026).orElseThrow(() -> new BalanceNotFoundException(empId, LeaveType.LWP));
                balanceUnpaid.setUsedDays(balanceUnpaid.getUsedDays() - approval.getApprovedUnpaidDays());
                balanceRepo.save(balanceUnpaid);
            }
        }

        request.setStatus(LeaveStatus.CANCELLED);
        balanceRepo.save(balance);
        repo.save(request);
        return Mapper.leaveRequestToDto(request);
    }

    /*
     * Most probably remove because filtering is happening at client side
     * */
    public List<LeaveRequestDto> getPendingLeaves(String role) throws AccessDeniedException {
        if (role == null) {
            throw new BusinessException("Role must not be null.");
        }

        List<LeaveRequest> requests;

        if (Role.HOD.toString().equals(role)) {
            requests = repo.findAllPendingLeaveForHOD();
        } else if (Role.HR.toString().equals(role)) {
            requests = repo.findAllPendingLeaveForHR();
        } else {
            throw new BusinessException("Only HOD or HR can view pending leaves.");
        }

        if (requests == null)
            requests = new ArrayList<LeaveRequest>();

        return requests.stream().map(Mapper::leaveRequestToDto).toList();
    }

    public List<LeaveRequestDto> getAllPendingLeaves() {
        return repo.findAllLeaves().stream().map(Mapper::leaveRequestToDto).toList();
    }

    public List<LeaveRequestDto> getHodLeaveByDepartment(Authentication auth) {
        String email = auth.getName();
        Employee employee = empRepo.findByEmail(email).orElseThrow(() -> new EmployeeNotFoundException(email));
        return repo.findAllLeavesForHod(employee.getDepartment()).stream().map(Mapper::leaveRequestToDto).toList();
    }

    public Page<LeaveRequestDto> getAllPendingLeaves(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "requestedAt"));
        Page<LeaveRequest> leavePage = repo.findLeavePage(pageable);

        List<LeaveRequest> leaves = leavePage.getContent();

        if (leaves.isEmpty())
            return Page.empty(pageable);

        List<Long> leaveIds = leaves.stream().map(LeaveRequest::getId).toList();

        Map<Long, List<LeaveApprovalDto>> approvalMap = fetchApprovalMap(leaveIds);

        List<LeaveRequestDto> dtoList = leaves.stream().map(lr -> {
            LeaveRequestDto dto = Mapper.leaveRequestToDtoWithoutApprover(lr);
            dto.setApprovalDto(approvalMap.getOrDefault(lr.getId(), Collections.emptyList()));
            return dto;
        }).toList();

        return new PageImpl<>(dtoList, pageable, leavePage.getTotalElements());
    }

    public Page<LeaveRequestDto> getHodLeaveByDepartment(
            Authentication auth,
            int page,
            int size
    ) {
        String email = auth.getName();

        Employee employee = empRepo.findByEmail(email)
                .orElseThrow(() -> new EmployeeNotFoundException(email));

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("requestedAt").descending()
        );

        // 1️⃣ Fetch paginated leaves
        Page<LeaveRequest> leavePage =
                repo.findHodLeavePage(employee.getDepartment(), pageable);

        List<LeaveRequest> leaves = leavePage.getContent();

        if (leaves.isEmpty()) {
            return Page.empty(pageable);
        }

        // 2️⃣ Extract IDs
        List<Long> leaveIds = leaves.stream()
                .map(LeaveRequest::getId)
                .toList();

        // 3️⃣ Fetch approvals in ONE query
        Map<Long, List<LeaveApprovalDto>> approvalMap =
                fetchApprovalMap(leaveIds);

        // 4️⃣ Map + merge
        List<LeaveRequestDto> dtoList = leaves.stream()
                .map(lr -> {
                    LeaveRequestDto dto = Mapper.leaveRequestToDtoWithoutApprover(lr);
                    dto.setApprovalDto(
                            approvalMap.getOrDefault(lr.getId(), List.of())
                    );
                    return dto;
                })
                .toList();

        return new PageImpl<>(
                dtoList,
                pageable,
                leavePage.getTotalElements()
        );
    }


    private Map<Long, List<LeaveApprovalDto>> fetchApprovalMap(List<Long> leaveIds) {
        List<LeaveApproval> approval = approvalRepo.findByLeaveRequestIds(leaveIds);

        return approval.stream().map(Mapper::LeaveApprovalToDto).collect(Collectors.groupingBy(LeaveApprovalDto::getLeaveRequestId));
    }
}
