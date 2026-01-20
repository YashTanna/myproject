//package com.Backend.Management.App.scheduler;
//
//import com.Backend.Management.App.model.EmployeeLeaveBalance;
//import com.Backend.Management.App.repository.EmployeeLeaveBalanceRepository;
//import com.Backend.Management.App.repository.SalarySlipRepository;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//
//@SpringBootTest
//public class EmployeeBalanceSchedulerTest {
//
//    @Autowired
//    private EmployeeBalanceScheduler scheduler;
//
//    @Autowired
//    private EmployeeLeaveBalanceRepository repo;
//
//    @Test
//    public void testScheduler(){
//        long before = repo.count();
//
//        scheduler.generateLeaveBalance();
//
//        long after = repo.count();
//
//        assert(after > before);
//    }
//}
