package com.Backend.Management.App.repository;

import com.Backend.Management.App.model.AttendanceOverride;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttendanceOverrideRepository extends JpaRepository<AttendanceOverride, Integer> {

    @Query("""
        SELECT ao
        FROM AttendanceOverride ao
        WHERE ao.employee.id = :empId
            AND YEAR(ao.date) = :year
            AND MONTH(ao.date) = :month
    """)
    List<AttendanceOverride> findByEmployeeAndMonth(
            @Param("empId") Long empId,
            @Param("year") int year,
            @Param("month")  int month
    );

}
