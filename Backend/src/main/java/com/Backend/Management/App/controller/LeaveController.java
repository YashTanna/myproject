package com.Backend.Management.App.controller;

import com.Backend.Management.App.dto.*;
import com.Backend.Management.App.service.EmployeeService;
import com.Backend.Management.App.service.LeaveApprovalService;
import com.Backend.Management.App.service.LeaveRequestService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/leaves")
@SecurityRequirement(name = "Bearer Authentication")
@Slf4j
public class LeaveController {

    private final LeaveRequestService service;

    private final LeaveApprovalService serviceApprove;

    private final EmployeeService serviceEmployee;

    public LeaveController(LeaveRequestService service, LeaveApprovalService serviceApprove, EmployeeService serviceEmployee) {
        this.service = service;
        this.serviceApprove = serviceApprove;
        this.serviceEmployee = serviceEmployee;
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @PostMapping("/request")
    public ResponseEntity<LeaveRequestDto> createLeaveRequest(@RequestBody @Valid CreateLeaveRequestDto dto, Principal principal) throws BadRequestException {
        return ResponseEntity.ok(service.createLeaveRequest(serviceEmployee.getIdByEmail(principal.getName()), dto));
    }

    @GetMapping("/show")
    public ResponseEntity<List<LeaveRequestDto>> showAllLeaveRequest(Principal principal) {
        return ResponseEntity.ok(service.getAllLeaveRequest(serviceEmployee.getIdByEmail(principal.getName())));
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @GetMapping("/cancel/{id}")
    public ResponseEntity<LeaveRequestDto> cancelLeave(@PathVariable Long id) throws BadRequestException {
        return ResponseEntity.ok(service.cancelLeave(id));
    }

    @PreAuthorize("hasAnyRole('HOD','HR')")
    @GetMapping("/pending")
    public ResponseEntity<List<LeaveRequestDto>> getPendingLeave() throws AccessDeniedException {
        return ResponseEntity.ok(service.getAllPendingLeaves());
    }

    @GetMapping("/pending/hod")
    public ResponseEntity<List<LeaveRequestDto>> getPendingLeaveOfHod(Authentication authentication) {
//        log.info("Authentication : {}", authentication);
        System.out.println("Authentication : " + authentication);
        return ResponseEntity.ok(service.getHodLeaveByDepartment(authentication));
    }

    @PreAuthorize("hasAnyRole('HOD')")
    @PostMapping("/approve-hod")
    public ResponseEntity<LeaveApprovalDto> approveLeaveByHOD(@RequestBody @Valid CreateLeaveApprovalDto dto, Authentication authentication) throws BadRequestException {
        LeaveApprovalDto res = serviceApprove.approveLeaveByHOD(dto, authentication);
        return ResponseEntity.ok(res);
    }

    @PreAuthorize("hasAnyRole('HR')")
    @PostMapping("/approve-hr")
    public ResponseEntity<LeaveApprovalDto> approveLeaveByHR(@RequestBody @Valid CreateLeaveApprovalDto dto, Authentication authentication) throws BadRequestException {
        LeaveApprovalDto res = serviceApprove.approveLeaveByHR(dto, authentication);
        return ResponseEntity.ok(res);
    }

    private boolean hasRole(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_HOD"));
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @GetMapping("/report")
    public ResponseEntity<List<MonthlyLeaveReportDto>> getMonthlyLeaveReport(
            @RequestParam(name = "month") int month,
            @RequestParam(name = "year") int year
    ) {
//        return ResponseEntity.ok(serviceApprove.getMonthlyReport(Integer.parseInt(month),Integer.parseInt(year)));
        return ResponseEntity.ok(serviceApprove.getMonthlyReport(month, year));
    }

}
