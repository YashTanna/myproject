package com.Backend.Management.App.service.helper;

import com.Backend.Management.App.model.Employee;
import com.Backend.Management.App.model.LeaveDuration;
import com.Backend.Management.App.model.LeaveRequest;
import com.Backend.Management.App.model.LeaveStatus;
import com.Backend.Management.App.repository.AttendanceOverrideRepository;
import com.Backend.Management.App.repository.LeaveRequestRepository;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Component
public class WorkingDayCalculator {

    private final LeaveRequestRepository leaveRepo;

    private final AttendanceOverrideRepository aoRepo;

    public WorkingDayCalculator(LeaveRequestRepository leaveRepo, AttendanceOverrideRepository aoRepo) {
        this.leaveRepo = leaveRepo;
        this.aoRepo = aoRepo;
    }

    public double calculateEffectiveWorkingDays(Employee employee, int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        int totalDaysInMonth = yearMonth.lengthOfMonth();
        double workingDays = 0;

        List<LeaveRequest> allLeaves = leaveRepo.findLeavesForMonth(employee.getId(), year, month)
                .stream()
                .filter(l -> l.getStatus() == LeaveStatus.APPROVED)
                .toList();

//        Set<LocalDate> manualAbsences = aoRepo.findByEmployeeAndMonth(employee.getId(), year, month)
//                .stream()
//                .map(AttendanceOverride::getDate)
//                .collect(Collectors.toSet());

        for (int day = 1; day <= totalDaysInMonth; day++) {
            LocalDate date = yearMonth.atDay(day);

            if (isWeekend(date, employee.getDepartment())) {
                continue;
            }

//            if (manualAbsences.contains(date)) {
//                continue;
//            }

            double dayValue = getDayValueBasedOnLeave(date, allLeaves);
            workingDays += dayValue;
        }

        return workingDays;
    }

    private boolean isWeekend(LocalDate date, String department) {
        DayOfWeek dow = date.getDayOfWeek();

        if (dow == DayOfWeek.SUNDAY)
            return true;

        if ("PRODUCTION".equalsIgnoreCase(department)) {
            if (dow == DayOfWeek.SATURDAY) {
                int weekNumber = (date.getDayOfWeek().getValue() - 1) / 7 + 1;
                return weekNumber == 2 || weekNumber == 4;
            }
        } else {
            return false;
        }

        return false;
    }

    private double getDayValueBasedOnLeave(LocalDate date, List<LeaveRequest> leaves) {
        for (LeaveRequest lr : leaves) {
            if (!date.isBefore(lr.getFromDate()) && !date.isAfter(lr.getToDate())) {
                if (lr.getLeaveDuration() == LeaveDuration.HALF)
                    return 0.5;

                return 0.0;
            }
        }
        return 1.0;
    }
}
