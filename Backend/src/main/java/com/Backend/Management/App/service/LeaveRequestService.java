package com.Backend.Management.App.service;

import com.Backend.Management.App.configurer.Mapper;
import com.Backend.Management.App.dto.CreateLeaveRequestDto;
import com.Backend.Management.App.dto.LeaveRequestDto;
import com.Backend.Management.App.exception.*;
import com.Backend.Management.App.model.*;
import com.Backend.Management.App.repository.EmployeeLeaveBalanceRepository;
import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.repository.LeaveRequestRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.AccessDeniedException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class LeaveRequestService {

    private final LeaveRequestRepository repo;

    private final EmployeeRepository empRepo;

    private final EmployeeLeaveBalanceRepository balanceRepo;


    public LeaveRequestService(LeaveRequestRepository repo, EmployeeRepository empRepo, EmployeeLeaveBalanceRepository balanceRepo) {
        this.repo = repo;
        this.empRepo = empRepo;
        this.balanceRepo = balanceRepo;
    }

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

        if (leaveDto.getFromDate().isBefore(today)) {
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
//        if (balance.getRemainingDays() < requestedDays) {
//            throw new BusinessException(
//                    "Insufficient Leave Balance. Available: " + balance.getRemainingDays()
//            );
//        }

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
        req.setStatus(LeaveStatus.HOD_PENDING);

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
}
