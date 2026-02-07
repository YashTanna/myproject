package com.Backend.Management.App.controller;

import com.Backend.Management.App.dto.AttendanceOverrideDto;
import com.Backend.Management.App.service.AttendanceOverrideService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/attendance")
public class AttendanceController {


    private final AttendanceOverrideService attendanceOverrideService;

    public AttendanceController(AttendanceOverrideService attendanceOverrideService) {
        this.attendanceOverrideService = attendanceOverrideService;
    }

    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    @PostMapping("/override")
    public ResponseEntity<AttendanceOverrideDto> create(@RequestBody @Valid AttendanceOverrideDto dto, Principal principal) {
        return ResponseEntity.ok(attendanceOverrideService.create(dto, principal));
    }
}
