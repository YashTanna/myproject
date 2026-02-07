package com.Backend.Management.App.repository;

import com.Backend.Management.App.model.LeaveRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {


    List<LeaveRequest> findByEmployeeIdOrderByFromDateDesc(Long empId);


    @Query("""
                SELECT lr FROM LeaveRequest lr
                WHERE lr.employee.id = :empId
                AND (lr.status = 'APPROVED' OR lr.status = 'PARTIALLY_APPROVED')
                AND (
                    (MONTH(lr.fromDate) = :month AND YEAR(lr.fromDate) = :year) OR
                    (MONTH(lr.toDate) = :month AND YEAR(lr.toDate) = :year)
                )
            """)
    List<LeaveRequest> findLeavesForMonth(Long empId, int year, int month);

    @Query("""
                SELECT lr FROM LeaveRequest lr
                WHERE lr.employee.id = :empId
                AND lr.status <> 'CANCELLED'
                AND (
                    (:fromDate BETWEEN lr.fromDate AND lr.toDate) OR
                    (:toDate BETWEEN lr.fromDate AND lr.toDate) OR
                    (lr.fromDate BETWEEN :fromDate AND :toDate) OR
                    (lr.toDate BETWEEN :fromDate AND :toDate)
                )
            """)
    List<LeaveRequest> findOverlappingLeaves(Long empId, java.time.LocalDate fromDate, java.time.LocalDate toDate);

    @Query("""
                SELECT lr FROM LeaveRequest lr
                WHERE lr.status = com.Backend.Management.App.model.LeaveStatus.HOD_PENDING
            """)
    List<LeaveRequest> findAllPendingLeaveForHOD();

    @Query("""
                SELECT lr FROM LeaveRequest lr
                WHERE lr.status IN (
                    com.Backend.Management.App.model.LeaveStatus.HOD_PARTIALLY_APPROVED,
                    com.Backend.Management.App.model.LeaveStatus.HOD_APPROVED
                )
            """)
    List<LeaveRequest> findAllPendingLeaveForHR();

    @Query("""
                SELECT lr
                FROM LeaveRequest lr
                JOIN FETCH lr.employee e
                LEFT JOIN FETCH lr.approvals a
            """)
    List<LeaveRequest> findAllLeaves();

    @Query("""
                SELECT DISTINCT lr
                FROM LeaveRequest lr
                JOIN FETCH lr.employee e
                LEFT JOIN FETCH lr.approvals a
                WHERE e.department = :department
            """)
    List<LeaveRequest> findAllLeavesForHod(String department);

    @Query("""
            SELECT lr
            FROM LeaveRequest lr
            JOIN FETCH lr.employee e
            ORDER BY lr.requestedAt DESC
            """)
    Page<LeaveRequest> findLeavePage(Pageable pageable);

    @Query("""
            SELECT lr
                FROM LeaveRequest lr
                    JOIN FETCH lr.employee e
                        WHERE e.department = :department
                            ORDER BY lr.requestedAt DESC
            """)
    Page<LeaveRequest> findHodLeavePage(
            @Param("department") String department,
            Pageable pageable
    );

    @Query("""
                SELECT lr
                FROM LeaveRequest lr
                JOIN FETCH lr.employee e
                WHERE lr.id = :id
            """)
    LeaveRequest findByLeaveRequestId(Long id);

    @Query("""
            SELECT lr
            FROM LeaveRequest lr
            LEFT JOIN FETCH lr.approvals
            where lr.employee.id = :empId
            order BY lr.fromDate DESC
            """)
    List<LeaveRequest> findLeaveWithApprovals(Long empId);
}
