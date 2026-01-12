package com.Backend.Management.App.repository;

import com.Backend.Management.App.dto.MonthlyLeaveReportDto;
import com.Backend.Management.App.model.LeaveApproval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LeaveApprovalRepository extends JpaRepository<LeaveApproval,Long> {

//    @Query("""
//            SELECT new com.Backend.Management.App.dto.MonthlyLeaveReportDto(
//                e.id,
//                CONCAT(e.firstName, ' ',e.lastName),
//                e.department,
//
//                SUM(CASE WHEN lr.leaveType = com.Backend.Management.App.model.LeaveType.CASUAL
//                THEN la.approvedDays ELSE 0 END),
//
//                SUM(CASE WHEN lr.leaveType = com.Backend.Management.App.model.LeaveType.SICK THEN la.approvedDays ELSE 0 END),
//                SUM(CASE WHEN lr.leaveType = com.Backend.Management.App.model.LeaveType.UNPAID THEN la.approvedDays ELSE 0 END),
//                SUM(CASE WHEN lr.leaveType IN(
//                    com.Backend.Management.App.model.LeaveType.SICK,
//                    com.Backend.Management.App.model.LeaveType.CASUAL
//                    ) THEN la.approvedDays ELSE 0 END
//                )
//            )
//            FROM LeaveApproval la
//            JOIN la.leaveRequest lr
//            JOIN lr.employee e
//            WHERE la.resultingStatus IN (
//                com.Backend.Management.App.model.LeaveStatus.APPROVED,
//                com.Backend.Management.App.model.LeaveStatus.HOD_APPROVED,
//                com.Backend.Management.App.model.LeaveStatus.HOD_PARTIALLY_APPROVED
//            )
//            AND FUNCTION('MONTH', lr.fromDate) = :month
//            AND FUNCTION('YEAR',lr.toDate) = :year
//            GROUP BY e.id, e.firstName, e.lastName, e.department
//            """)
//    List<MonthlyLeaveReportDto> getMonthlyLeaveReport(@Param("month") int month, @Param("year") int year);


    @Query("""
        SELECT new com.Backend.Management.App.dto.MonthlyLeaveReportDto(
            e.id,
            CONCAT(e.firstName, ' ', e.lastName),
            e.department,
            CAST(SUM(CASE WHEN lr.leaveType = com.Backend.Management.App.model.LeaveType.CASUAL THEN la.approvedDays ELSE 0 END) AS integer),
            CAST(SUM(CASE WHEN lr.leaveType = com.Backend.Management.App.model.LeaveType.SICK THEN la.approvedDays ELSE 0 END) AS integer),
            CAST(SUM(CASE WHEN lr.leaveType = com.Backend.Management.App.model.LeaveType.UNPAID THEN la.approvedDays ELSE 0 END) AS integer),
            CAST(SUM(CASE WHEN lr.leaveType IN (com.Backend.Management.App.model.LeaveType.SICK, com.Backend.Management.App.model.LeaveType.CASUAL) THEN la.approvedDays ELSE 0 END) AS integer)
        )
        FROM LeaveApproval la
        JOIN la.leaveRequest lr
        JOIN lr.employee e
        WHERE
            lr.status NOT IN (
                com.Backend.Management.App.model.LeaveStatus.CANCELLED,
                com.Backend.Management.App.model.LeaveStatus.REJECTED
            )
        AND la.resultingStatus IN (
            com.Backend.Management.App.model.LeaveStatus.APPROVED,
            com.Backend.Management.App.model.LeaveStatus.HOD_APPROVED,
            com.Backend.Management.App.model.LeaveStatus.HOD_PARTIALLY_APPROVED
        )
        AND FUNCTION('MONTH', lr.fromDate) = :month
        AND FUNCTION('YEAR', lr.fromDate) = :year
        GROUP BY e.id, e.firstName, e.lastName, e.department
    """)

    List<MonthlyLeaveReportDto> getMonthlyLeaveReport(@Param("month") int month, @Param("year") int year);
}
