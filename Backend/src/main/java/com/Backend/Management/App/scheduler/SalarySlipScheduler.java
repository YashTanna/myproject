package com.Backend.Management.App.scheduler;

import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.service.EmployeeService;
import com.Backend.Management.App.service.SalarySlipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class SalarySlipScheduler {

    private final SalarySlipService service;

    private final EmployeeRepository empRepo;

    public SalarySlipScheduler(SalarySlipService service, EmployeeRepository empRepo) {
        this.service = service;
        this.empRepo = empRepo;
    }


    @Scheduled(cron = "0 0 10 1 * *")
    public void generateMonthlySalarySlip(){
        LocalDate today = LocalDate.now();
        int year = today.getYear();
        int month = today.getMonthValue()- 1;
        if(month == 0){
            month = 12;
            year = year-1;
        }

        final int finalYear = year;
        final int finalMonth = month;

        empRepo.findAll().forEach(e -> {
            try {
                service.generateSalarySlip(e,null, finalYear, finalMonth);
            } catch (Exception ex) {
                System.out.println("Salary slip already exists for employee: " + e.getId());
            }
        });
    }
}
