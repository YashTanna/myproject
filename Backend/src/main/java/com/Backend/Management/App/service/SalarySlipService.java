package com.Backend.Management.App.service;

import com.Backend.Management.App.configurer.Mapper;
import com.Backend.Management.App.dto.SalarySlipDto;
import com.Backend.Management.App.exception.EmployeeNotFoundException;
import com.Backend.Management.App.model.*;
import com.Backend.Management.App.repository.EmployeeLeaveBalanceRepository;
import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.repository.LeaveRequestRepository;
import com.Backend.Management.App.repository.SalarySlipRepository;
import org.apache.coyote.BadRequestException;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SalarySlipService {

    private final SalarySlipRepository repo;

    private final EmployeeRepository repoEmp;

    private final EmployeeLeaveBalanceRepository repoBalance;

    private final LeaveRequestRepository repoLeave;

    private final ModelMapper mapper;

    public SalarySlipService(SalarySlipRepository repo, EmployeeRepository repoEmp, EmployeeLeaveBalanceRepository repoBalance, LeaveRequestRepository repoLeave, ModelMapper mapper) {
        this.repo = repo;
        this.repoEmp = repoEmp;
        this.repoBalance = repoBalance;
        this.repoLeave = repoLeave;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<SalarySlipDto> getSalarySlipFromId(Long empId) {
        List<SalarySlip> slip = repo.findByEmployee_IdOrderByYearDescMonthDesc(empId);

        return slip.stream().map(Mapper::SalarySlipToDto).toList();
    }

    @Transactional
    public void deleteSalarySlip(Long id) {
        repo.deleteById(id);
    }

    public SalarySlipDto generateSalarySlip(Employee employee, Long id, int year, int month) throws BadRequestException {

        if (employee == null) {
            if (id == null) {
                throw new IllegalArgumentException("Employee and empId can not be null at same time");
            } else {
                employee = repoEmp.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
            }
        }

        if (repo.findByEmployee_IdAndYearAndMonth(employee.getId(), year, month).isPresent()) {
            throw new BadRequestException("already exists");
        }

        List<LeaveRequest> AllLeaves = repoLeave.findLeavesForMonth(employee.getId(), year, month);

        List<LeaveRequest> leaves = AllLeaves.stream().filter(le -> le.getStatus() != LeaveStatus.REJECTED && le.getStatus() != LeaveStatus.CANCELLED).toList();

        Map<LeaveType, Double> leaveDaysByType = new HashMap<>();

        for (LeaveRequest lr : leaves) {
            LeaveType type = lr.getLeaveType();
            double days = calculateLeaveDaysInMonth(lr, year, month);
            leaveDaysByType.merge(type, days, Double::sum);
        }

        double paidLeave = 0;
        double unpaidLeave = 0;

        /*
         * With this we calculate how much paid leave and unpaid leave is taken by employee,
         * and also update the leave balance of that employee in EmployeeBalance Table
         */
        for (Map.Entry<LeaveType, Double> entry : leaveDaysByType.entrySet()) {
            LeaveType type = entry.getKey();
            double monthDays = entry.getValue();

            // EmployeeLeaveBalance balance = repoBalance.findByEmployee_IdAndYearAndLeaveType(empId,year,type);
            // Removed updating balance here to prevent double counting

            if (type == LeaveType.LWP) {
                unpaidLeave += monthDays;
            } else {
                paidLeave += monthDays;
            }
        }

        double perDaySalary = employee.getBaseSalary() / 30;

        double paidLeaveEncashmentAmount = 0.0;
        double paidLeaveEncashmentDays = 0.0;

        if (month == 12) {
            double remainingPaidLeaves = repoBalance.getRemainingPaidLeave(employee.getId(), year, List.of(LeaveType.CL, LeaveType.SL));
            paidLeaveEncashmentAmount = remainingPaidLeaves * perDaySalary;
            paidLeaveEncashmentDays = remainingPaidLeaves;
        }

        double unpaidLeaveDeduction = unpaidLeave * perDaySalary;

        double pfEmployee = employee.getBaseSalary() * 0.12;
        double pfEmployer = employee.getBaseSalary() * 0.12;
        double professionalTax = employee.getBaseSalary() > 25000 ? 200.0 : 0.0;

        double totalDeductions = unpaidLeaveDeduction + pfEmployee + professionalTax;
        double netSalary = employee.getBaseSalary() + paidLeaveEncashmentAmount - totalDeductions;

        SalarySlip slip = new SalarySlip();
        slip.setEmployee(employee);
        slip.setYear(year);
        slip.setMonth(month);
        slip.setBaseSalary(employee.getBaseSalary());
        slip.setPaidLeaveDays(paidLeave);
        slip.setUnpaidLeaveDays(unpaidLeave);
        slip.setPfEmployee(pfEmployee);
        slip.setPfEmployer(pfEmployer);
        slip.setProfessionalTax(professionalTax);
        slip.setDeductions(totalDeductions);
        slip.setNetSalary(netSalary);
        slip.setGeneratedAt(LocalDateTime.now());
        slip.setLeaveRequests(leaves);
        slip.setTotalEarning(employee.getBaseSalary() + paidLeaveEncashmentAmount);
        slip.setPaidLeaveEncashmentAmount(paidLeaveEncashmentAmount);
        slip.setPaidLeaveEncashmentDays(paidLeaveEncashmentDays);

        repo.save(slip);

        return Mapper.SalarySlipToDto(slip);
    }

    /*
     * This is the helper method to count leave days in month.
     * In the case where leave is from 29/01/2026 to 03/02/2026,
     * then during generating salary slip of month Jan, it calculates day from 29 to 31.
     * and rest of the leave days will be count in next month salary slip
     * */

    public double calculateLeaveDaysInMonth(LeaveRequest lr, int year, int month) {

        LocalDate monthStart = YearMonth.of(year, month).atDay(1);
        LocalDate monthEnd = YearMonth.of(year, month).atEndOfMonth();

        LocalDate leaveStart = lr.getFromDate();
        LocalDate leaveEnd = lr.getToDate();

        LocalDate effectiveStart = leaveStart.isAfter(monthStart) ? leaveStart : monthStart;
        LocalDate effectiveEnd = leaveEnd.isBefore(monthEnd) ? leaveEnd : monthEnd;

        return ChronoUnit.DAYS.between(effectiveStart, effectiveEnd) + 1;

    }
}
