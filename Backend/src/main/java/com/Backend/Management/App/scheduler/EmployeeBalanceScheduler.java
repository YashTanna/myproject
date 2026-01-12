package com.Backend.Management.App.scheduler;

import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.service.EmployeeLeaveBalanceService;
import com.Backend.Management.App.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class EmployeeBalanceScheduler {

    private final EmployeeLeaveBalanceService service;

    private final EmployeeRepository repoEmp;

    public EmployeeBalanceScheduler(EmployeeLeaveBalanceService service, EmployeeRepository repoEmp) {
        this.service = service;
        this.repoEmp = repoEmp;
    }


    @Scheduled(cron = "0 0 0 1 1 *")
    public void generateLeaveBalance(){

        LocalDate today = LocalDate.now();
        final int year = today.getYear();

        repoEmp.findAll().forEach(e -> {
            try {
                service.createByEmployeeId(e,null, year);
            } catch (Exception ex) {
                System.out.println("Failed to create leave balance for employee: " + e.getId());
            }
        });

    }
}
