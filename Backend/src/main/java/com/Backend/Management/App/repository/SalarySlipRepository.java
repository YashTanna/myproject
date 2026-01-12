package com.Backend.Management.App.repository;

import com.Backend.Management.App.model.SalarySlip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SalarySlipRepository extends JpaRepository<SalarySlip,Long> {

    Optional<SalarySlip> findByEmployee_IdAndYearAndMonth(Long empId,Integer year,Integer month);

    List<SalarySlip> findByEmployee_IdOrderByYearDescMonthDesc(Long empId);

}
