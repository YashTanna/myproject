package com.Backend.Management.App.controller;

import com.Backend.Management.App.dto.*;
import com.Backend.Management.App.service.EmployeeService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.apache.coyote.BadRequestException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/employees")
@SecurityRequirement(name = "Bearer Authentication")
public class EmployeeController {

    private final EmployeeService service;

    private final BCryptPasswordEncoder encoder;

    public EmployeeController(EmployeeService service, BCryptPasswordEncoder encoder) {
        this.service = service;
        this.encoder = encoder;
    }

    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    @PostMapping("/add")
    public ResponseEntity<EmployeeDto> addEmployee(@RequestBody @Valid EmployeeDto dto) {
        dto.setPasswordHash(encoder.encode(dto.getPasswordHash()));
        System.out.println("Inside Controller " + dto);
        return ResponseEntity.ok(service.createEmployee(dto));
    }

    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    @GetMapping("/{empId}")
    public ResponseEntity<EmployeeDto> getEmployeeById(@PathVariable Long empId) {
        return ResponseEntity.ok(service.findEmployeeById(empId));
    }

    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    @GetMapping
    public ResponseEntity<List<EmployeeMinimalView>> getAllEmployee() {
        return ResponseEntity.ok(service.getAllMinimal());
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @GetMapping("/{id}/details")
    public ResponseEntity<EmployeeDto> getEmployeeDetails(@PathVariable Long id) {
        return ResponseEntity.ok(service.getEmployeeFullDetail(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    @DeleteMapping("/{empId}")
    public ResponseEntity<EmployeeDto> deleteEmployee(@PathVariable Long empId) {
        return ResponseEntity.ok(service.deleteEmployee(empId));
    }

    @PreAuthorize("hasAnyRole('ADMIN','HR','EMPLOYEE','HOD')")
    @GetMapping("/profile")
    public ResponseEntity<EmployeeDto> showOwnDetail(Principal principal) {
        return ResponseEntity.ok(service.findEmployeeByEmail(principal.getName()));
    }

    @PreAuthorize("hasAnyRole('ADMIN','HR','EMPLOYEE','HOD')")
    @PatchMapping("/change-password")
    @ResponseBody
    public ResponseEntity<Map<String, String>> changePassword(@RequestBody @Valid ChangePasswordDto dto, Principal principal) throws BadRequestException {
        Map<String, String> res = new HashMap<String, String>();
        res.put("message", "Password changed Successfully");
        service.updatePassword(service.getIdByEmail(principal.getName()), dto);
        return ResponseEntity.ok(res);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/manager")
    public ResponseEntity<List<ManagerDto>> getAllManager() {
        return ResponseEntity.ok(service.getAllManager());
    }

    @PreAuthorize("hasAnyRole('ADMIN','HR','EMPLOYEE','HOD','MANAGER')")
    @GetMapping("/subordinators")
    public ResponseEntity<List<SubordinateDto>> getAllSubOrdinators(Principal principal) {
        List<SubordinateDto> dtos = service.getAllSubordinators(service.getIdByEmail(principal.getName()));
        return ResponseEntity.ok(dtos);
    }

    @PatchMapping("/me/profile")
    public ResponseEntity<EmployeeDto> updateProfileByUser(@RequestBody UpdateMyProfile dto, Principal principal) {
        Long empId = service.getIdByEmail(principal.getName());
        return ResponseEntity.ok(service.updateMyProfile(empId, dto));
    }

    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    @GetMapping("/basic")
    public ResponseEntity<List<EmployeeBasicDto>> getAllBasic(Principal principal) {
        Long empId = service.getIdByEmail(principal.getName());
        return ResponseEntity.ok(service.getAllBasicEmployee(empId));
    }
}
