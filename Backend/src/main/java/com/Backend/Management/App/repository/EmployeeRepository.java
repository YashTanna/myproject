package com.Backend.Management.App.repository;

import com.Backend.Management.App.dto.EmployeeForSalarySlipDto;
import com.Backend.Management.App.dto.EmployeeMinimalView;
import com.Backend.Management.App.dto.ManagerDto;
import com.Backend.Management.App.dto.SubordinateDto;
import com.Backend.Management.App.model.Employee;
import com.Backend.Management.App.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee,Long> {

    List<Employee> findByDepartment(String department);

    Optional<Employee> findByEmail(String email);

    @Query("SELECT e.id FROM Employee e WHERE e.email = :email")
    Optional<Long> findEmployeeIdByEmail(@Param("email") String email);


    @Query("""
    SELECT new com.Backend.Management.App.dto.ManagerDto(e.id, e.firstName, e.lastName, e.employeeCode, e.phone)
    FROM Employee e WHERE :role MEMBER OF e.role
    """)
    List<ManagerDto> findManagersByRole(@Param("role") Role role);

    @Query("SELECT DISTINCT e FROM Employee e " +
            "LEFT JOIN FETCH e.address " +
            "LEFT JOIN FETCH e.role " +
            "LEFT JOIN FETCH e.emergencyContacts " +
            "WHERE e.isActive = true")
    List<Employee> findAllActiveEmployeesDetailed();

    @Query("""
            SELECT new com.Backend.Management.App.dto.SubordinateDto(e.id,e.firstName,e.lastName,e.employeeCode,e.phone)
            FROM Employee e WHERE e.manager.id = :empId
            """)
    List<SubordinateDto> findSubordinators(@Param("empId") Long empId);

    @Query("""
        select e from Employee e
        left join fetch e.leaveBalances
        left join fetch e.emergencyContacts
        left join fetch e.subordinates s
        left join fetch s.address
        where e.id = :id
    """)
    Employee findByIdWithAssociations(@Param("id") Long id);


    @Query("""
            SELECT e from Employee e
            left join fetch e.leaveBalances
            left join fetch e.emergencyContacts
            left join fetch e.subordinates
            left join fetch e.address
            """)
    List<Employee> getAllEmployee();

//    @Query("""
//            SELECT new com.Backend.Management.App.dto.EmployeeMinimalDto(
//                e.id,
//                e.firstName,
//                e.lastName,
//                e.email,
//                e.employeeCode,
//                e.department,
//                e.designation,
//                e.role,
//                e.isActive
//            )
//            FROM Employee e
//            """)
//    List<EmployeeMinimalDto> findAllMinimal();

    List<EmployeeMinimalView> findAllBy();

    @Query("""
            SELECT e from Employee e
            LEFT JOIN FETCH e.address
            LEFT JOIN FETCH e.subordinates s
            LEFT JOIN FETCH s.address
            LEFT JOIN FETCH e.manager
            where e.id = :id
            """)
    Employee findEmployeeFullById(@Param("id") Long id);

    @Query("""
            SELECT new com.Backend.Management.App.dto.EmployeeForSalarySlipDto(
            e.id,
            e.baseSalary
            )
            FROM Employee e
            """)
    List<EmployeeForSalarySlipDto> findEmployeeForSalarySlip();

    @Query("""
            SELECT new com.Backend.Management.App.dto.EmployeeForSalarySlipDto(
            e.id,
            e.baseSalary
            )
            FROM Employee e
            where e.id = :empId
            """)
    Optional<EmployeeForSalarySlipDto> findEmployeeForSalarySlipById(Long empId);

    boolean existsByPhone(String phone);

}
