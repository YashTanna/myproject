package com.Backend.Management.App.Utils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Set;

public class BusinessDays {

    public static int countBusinessDays(LocalDate startDate, LocalDate endDate){

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Dates can not be null");
        }

        if(startDate.isAfter(endDate)){
            throw new IllegalArgumentException("Start date can not be after end date.");
        }

        Set<DayOfWeek> weekend = Set.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);

        int count = 0;
        LocalDate current = startDate;

        while (!current.isAfter(endDate)) {
            if (!weekend.contains(current.getDayOfWeek())) {
                count++;
            }
            current = current.plusDays(1); // IMPORTANT
        }

        return count;
    }

    public static int countWorkingDaysInMonth(Integer year, Integer month){
        YearMonth yearMonth = YearMonth.of(year,month);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();
        return countBusinessDays(start,end);
    }
}

