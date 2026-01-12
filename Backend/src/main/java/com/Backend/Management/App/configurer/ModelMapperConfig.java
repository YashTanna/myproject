package com.Backend.Management.App.configurer;

import com.Backend.Management.App.dto.LeaveApprovalDto;
import com.Backend.Management.App.dto.LeaveRequestMinimalDto;
import com.Backend.Management.App.dto.SalarySlipDto;
import com.Backend.Management.App.model.LeaveApproval;
import com.Backend.Management.App.model.LeaveRequest;
import com.Backend.Management.App.model.SalarySlip;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();

        // LeaveApproval → DTO mapping
        mapper.typeMap(LeaveApproval.class, LeaveApprovalDto.class)
                .setProvider(request -> new LeaveApprovalDto())
                .addMappings(m -> {
                    m.map(src -> src.getId(), LeaveApprovalDto::setId);
                    m.map(src -> src.getApprover() != null ? src.getApprover().getId() : null,
                            LeaveApprovalDto::setApproverId);
                    m.map(src -> src.getLeaveRequest() != null ? src.getLeaveRequest().getId() : null,
                            LeaveApprovalDto::setLeaveRequestId);
                    m.map(LeaveApproval::getApprovedFrom, LeaveApprovalDto::setApprovedFrom);
                    m.map(LeaveApproval::getApprovedTo, LeaveApprovalDto::setApprovedTo);
                    m.map(LeaveApproval::getApprovedDays, LeaveApprovalDto::setApprovedDays);
                    m.map(LeaveApproval::isRejected, LeaveApprovalDto::setRejected);
                    m.map(LeaveApproval::getComment, LeaveApprovalDto::setComment);
                    m.map(LeaveApproval::getApprovedAt, LeaveApprovalDto::setApprovedAt);
                    m.map(LeaveApproval::getResultingStatus, LeaveApprovalDto::setResultingStatus);
                });

        mapper.createTypeMap(SalarySlip.class, SalarySlipDto.class)
                .addMappings(m -> {
                    // employeeId mapping with null safety
                    m.map(src -> src.getEmployee() != null ? src.getEmployee().getId() : null,
                            SalarySlipDto::setEmployeeId);

                    // leaveRequests mapping with null safety
                    m.<List<LeaveRequestMinimalDto>>map(src -> {
                                List<LeaveRequest> list = src.getLeaveRequests();
                                if (list == null) return Collections.emptyList();

                                return list.stream()
                                        .map(lr -> mapper.map(lr, LeaveRequestMinimalDto.class))
                                        .collect(Collectors.toList());
                            },
                            SalarySlipDto::setLeaveRequests
                    );
                });

        return mapper;
    }
}
