package com.Backend.Management.App.repository;

import com.Backend.Management.App.model.EmployeeLeaveBalance;
import com.Backend.Management.App.model.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeLeaveBalanceRepository extends JpaRepository<EmployeeLeaveBalance,Long> {

    List<EmployeeLeaveBalance> findAllByEmployee_Id(Long id);

    Optional<EmployeeLeaveBalance> findByLeaveTypeAndEmployeeIdAndYear(LeaveType type,Long empId, int year);


    @Query("""
            SELECT COALESCE(SUM(b.allocatedDays - b.usedDays),0)
            FROM EmployeeLeaveBalance b
            WHERE b.employee.id = :empId
            AND b.year = :year
            AND b.leaveType IN (:paidTypes)
            """)
    double getRemainingPaidLeave(
            @Param("empId") double empId,
            @Param("year") int year,
            @Param("paidTypes") List<LeaveType> paidTypes
    );

}
