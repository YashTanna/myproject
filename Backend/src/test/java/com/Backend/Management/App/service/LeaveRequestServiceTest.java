//package com.Backend.Management.App.service;
//
//import com.Backend.Management.App.dto.CreateLeaveRequestDto;
//import com.Backend.Management.App.dto.LeaveRequestDto;
//import com.Backend.Management.App.model.LeaveType;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//
//import java.time.LocalDate;
//
//import static org.junit.jupiter.api.Assertions.assertNotNull;
//
//@SpringBootTest
//public class LeaveRequestServiceTest {
//
//    @Autowired
//    private LeaveRequestService service;
//
//    @Test
//    void testCreateLeave(){
//
//        Long empId = 13L;
//        CreateLeaveRequestDto dto = new CreateLeaveRequestDto(LeaveType.UNPAID, LocalDate.of(2026,5,11),LocalDate.of(2026,5,18),"Unpaid");
//
//        LeaveRequestDto result = service.createLeaveRequest(empId,dto);
//
//        assertNotNull(result);
//
//        System.out.println(result);
//
//
//    }
//
//}
