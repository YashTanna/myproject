package com.Backend.Management.App.controller;

import com.Backend.Management.App.model.LeavePolicy;
import com.Backend.Management.App.service.LeavePolicyService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/policy")
@SecurityRequirement(name = "Bearer Authentication")
public class LeavePolicyController {

    private final LeavePolicyService service;

    public LeavePolicyController(LeavePolicyService service) {
        this.service = service;
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @PostMapping("/add")
    public ResponseEntity<LeavePolicy> createPolicy(@RequestBody LeavePolicy policy){
        return ResponseEntity.ok(service.createLeavePolicy(policy));
    }

    @PreAuthorize("hasAnyRole('EMPLOYEE','ADMIN','HR','HOD')")
    @GetMapping("/show")
    public ResponseEntity<List<LeavePolicy>> showAllPolicy(){
        return ResponseEntity.ok(service.showAllPolicy());
    }

}
