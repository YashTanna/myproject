//package com.Backend.Management.App.service;
//
//import com.Backend.Management.App.dto.MonthlyLeaveReportDto;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.assertNotNull;
//
//@SpringBootTest
//public class LeaveApprovalServiceTest {
//
//    @Autowired
//    private LeaveApprovalService service;
//
//    @Test
//    void testMonthlyReport(){
//        int month = 1;
//        int year = 2026;
//
//        List<MonthlyLeaveReportDto> report = service.getMonthlyReport(month,year);
//
//        report.forEach(System.out::println);
//
//        assertNotNull(report);
//    }
//}
