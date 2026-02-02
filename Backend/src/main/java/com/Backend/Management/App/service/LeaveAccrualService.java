package com.Backend.Management.App.service;

import com.Backend.Management.App.model.Employee;
import com.Backend.Management.App.model.EmployeeLeaveBalance;
import com.Backend.Management.App.model.LeaveType;
import com.Backend.Management.App.repository.EmployeeLeaveBalanceRepository;
import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.repository.LeaveRequestRepository;
import com.Backend.Management.App.service.helper.WorkingDayCalculator;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.List;

@Service
public class LeaveAccrualService {

    private final EmployeeRepository empRepo;

    private final EmployeeLeaveBalanceRepository balanceRepo;

    private final LeaveRequestRepository leaveReqRepo;

    private final WorkingDayCalculator calculator;

    public LeaveAccrualService(EmployeeRepository empRepo, EmployeeLeaveBalanceRepository leaveRepo, LeaveRequestRepository leaveReqRepo, WorkingDayCalculator calculator) {
        this.empRepo = empRepo;
        this.balanceRepo = leaveRepo;
        this.leaveReqRepo = leaveReqRepo;
        this.calculator = calculator;
    }

    /*
     * Runs Automatically at 12:00 AM on the 1st Day of every month.
     * Credits PL based on the PREVIOUS month's work
     * */
    @Scheduled(cron = "0 0 0 1 * ?")
    @Transactional
    public void runMonthlyPLAccrual() {

        YearMonth lastMonth = YearMonth.now().minusMonths(1);
        List<Employee> allEmployees = empRepo.findAll();

        for (Employee emp : allEmployees) {

            if (!emp.isActive()) continue;

            double workedDays = calculator.calculateEffectiveWorkingDays(emp, lastMonth.getYear(), lastMonth.getMonthValue());

            int daysRequiredForOnePl = getRuleByDepartment(emp.getDepartment());

            creditPL(emp, workedDays, daysRequiredForOnePl, lastMonth.getYear());
        }
    }

    private void creditPL(Employee emp, double newWorkedDays, int divisor, int year) {
        EmployeeLeaveBalance balance = balanceRepo.findByLeaveTypeAndEmployeeIdAndYear(LeaveType.PL, emp.getId(), year)
                .orElseGet(() -> createNewBalance(emp, year));

        double totalAccumulatedDays = balance.getAccrualAccumulator() + newWorkedDays;

        int earnedPL = (int) (totalAccumulatedDays / divisor);

        double remainingAccumulatedDays = totalAccumulatedDays % divisor;

        if (earnedPL > 0) {
            balance.setAllocatedDays(balance.getAllocatedDays() + earnedPL);
        }

        balance.setAccrualAccumulator(remainingAccumulatedDays);
        balanceRepo.save(balance);
    }

    private int getRuleByDepartment(String department) {
        if ("PRODUCTION".equalsIgnoreCase(department)) {
            return 16;
        } else {
            return 20;
        }
    }

    private EmployeeLeaveBalance createNewBalance(Employee emp, int year) {
        EmployeeLeaveBalance b = new EmployeeLeaveBalance();
        b.setEmployee(emp);
        b.setYear(year);
        b.setLeaveType(LeaveType.PL);
        b.setAllocatedDays(0);
        b.setUsedDays(0);
        b.setAccrualAccumulator(0);
        return b;
    }
}
