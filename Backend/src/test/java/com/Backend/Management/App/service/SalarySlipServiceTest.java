//package com.Backend.Management.App.service;
//
//import com.Backend.Management.App.dto.SalarySlipDto;
//import org.apache.coyote.BadRequestException;
//import org.junit.jupiter.api.Assertions;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//
//import static org.junit.jupiter.api.Assertions.assertNotNull;
//
//@SpringBootTest
//public class SalarySlipServiceTest {
//
//    @Autowired
//    private SalarySlipService service;
//
//    @Test
//    void testGenerateSalarySlip() throws BadRequestException {
//        SalarySlipDto dto = service.generateSalarySlip(null,6L,2026,12);
/// /        assertNotNull(dto);
//        Assertions.assertEquals(17,dto.getPaidLeaveEncashmentDays());
//        Assertions.assertEquals(34000,dto.getPaidLeaveEncashmentAmount());
//        System.out.println(dto);
//    }
//
//}
