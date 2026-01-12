package com.Backend.Management.App.controller;

import com.Backend.Management.App.dto.EmployeeLeaveBalanceDto;
import com.Backend.Management.App.service.EmployeeLeaveBalanceService;
import com.Backend.Management.App.service.EmployeeService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/leave-balance")
@SecurityRequirement(name = "Bearer Authentication")
public class EmployeeLeaveBalanceController {

    private final EmployeeLeaveBalanceService service;

    private final EmployeeService serviceEmployee;

    public EmployeeLeaveBalanceController(EmployeeLeaveBalanceService service, EmployeeService serviceEmployee) {
        this.service = service;
        this.serviceEmployee = serviceEmployee;
    }

    @GetMapping("/show")
    public ResponseEntity<List<EmployeeLeaveBalanceDto>> getByEmpId(Principal principal){
        return ResponseEntity.ok(service.getByEmployeeId(serviceEmployee.getIdByEmail(principal.getName())));
    }

}
