package com.Backend.Management.App.controller;

import com.Backend.Management.App.dto.SalarySlipDto;
import com.Backend.Management.App.service.EmployeeService;
import com.Backend.Management.App.service.SalarySlipService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/salary-slip")
@SecurityRequirement(name = "Bearer Authentication")
public class SalarySlipController {

    private final SalarySlipService service;

    private final EmployeeService serviceEmployee;

    public SalarySlipController(SalarySlipService service, EmployeeService serviceEmployee) {
        this.service = service;
        this.serviceEmployee = serviceEmployee;
    }

    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    @GetMapping("/generate/{empId}")
    public ResponseEntity<SalarySlipDto> generateSalarySlip(@PathVariable Long empId) throws BadRequestException {
        return ResponseEntity.ok(service.generateSalarySlip(null,empId,2026,2));
    }

    @PreAuthorize("hasAnyRole('EMPLOYEE')")
    @GetMapping("/get")
    public ResponseEntity<List<SalarySlipDto>> getSalarySlip(Principal principal){
        return ResponseEntity.ok(service.getSalarySlipFromId(serviceEmployee.getIdByEmail(principal.getName())));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteSalarySlip(@PathVariable("id") Long id){
        service.deleteSalarySlip(id);
        return ResponseEntity.ok("Deleted Salary Slip.");
    }

}
