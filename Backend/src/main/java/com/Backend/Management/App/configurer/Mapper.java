package com.Backend.Management.App.configurer;

import com.Backend.Management.App.dto.*;
import com.Backend.Management.App.model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class Mapper {

    /*
     * It Maps LeaveRequest to LeaveRequestDto
     */

    //public static LeaveRequestDto leaveRequestToDto(LeaveRequest request) {
    //        LeaveRequestDto dto = new LeaveRequestDto();
    //        Employee employee = request.getEmployee();
    //        dto.setId(request.getId());
    //        dto.setName(employee.getFirstName() + " " + employee.getLastName());
    //        dto.setDepartment(employee.getDepartment());
    //        dto.setEmployeeId(employee.getId());
    //        dto.setLeaveType(request.getLeaveType());
    //        dto.setFromDate(request.getFromDate());
    //        dto.setToDate(request.getToDate());
    //        dto.setReason(request.getReason());
    //        dto.setRequestedDays(request.getRequestedDays());
    //        dto.setStatus(request.getStatus());
    //        dto.setRequestedAt(request.getRequestedAt());
    //        dto.setApprovalDto(request.getApprovals().stream().map(Mapper::LeaveApprovalToDto).toList());
    //        dto.setLeaveDuration(request.getLeaveDuration());
    //        return dto;
    //    }

    public static LeaveRequestDto leaveRequestToDto(LeaveRequest request) {
        LeaveRequestDto dto = Mapper.leaveRequestToDtoWithoutApprover(request);
        dto.setApprovalDto(request.getApprovals().stream().map(Mapper::LeaveApprovalToDto).toList());
        return dto;
    }

    public static LeaveRequestDto leaveRequestToDtoWithoutApprover(LeaveRequest request) {
        LeaveRequestDto dto = new LeaveRequestDto();
        Employee employee = request.getEmployee();
        dto.setId(request.getId());
        dto.setName(employee.getFirstName() + " " + employee.getLastName());
        dto.setDepartment(employee.getDepartment());
        dto.setEmployeeId(employee.getId());
        dto.setLeaveType(request.getLeaveType());
        dto.setFromDate(request.getFromDate());
        dto.setToDate(request.getToDate());
        dto.setReason(request.getReason());
        dto.setRequestedDays(request.getRequestedDays());
        dto.setStatus(request.getStatus());
        dto.setRequestedAt(request.getRequestedAt());
        dto.setLeaveDuration(request.getLeaveDuration());
        return dto;
    }

    /*
     * It Maps LeaveApproval to LeaveApprovalDto
     */
    public static LeaveApprovalDto LeaveApprovalToDto(LeaveApproval approval) {
        LeaveApprovalDto dto = new LeaveApprovalDto();
        dto.setId(approval.getId());
        dto.setApproverId(approval.getApprover().getId());
        dto.setLeaveRequestId(approval.getLeaveRequest().getId());
        dto.setApprovedFrom(approval.getApprovedFrom());
        dto.setApprovedTo(approval.getApprovedTo());
        dto.setApprovedDays(approval.getApprovedDays());
        dto.setRejected(approval.isRejected());
        dto.setComment(approval.getComment());
        dto.setApprovedAt(approval.getApprovedAt());
        dto.setResultingStatus(approval.getResultingStatus());
        dto.setApprovedPaidDays(approval.getApprovedPaidDays());
        dto.setApprovedUnpaidDays(approval.getApprovedUnpaidDays());
        return dto;
    }

    public static LeaveApproval toLeaveApprovalEntity(
            LeaveApprovalDto dto,
            Employee approver,
            LeaveRequest leaveRequest
    ) {
        if (dto == null) {
            return null;
        }

        LeaveApproval entity = new LeaveApproval();

        entity.setId(dto.getId());
        entity.setApprover(approver);
        entity.setLeaveRequest(leaveRequest);

        entity.setApprovedFrom(dto.getApprovedFrom());
        entity.setApprovedTo(dto.getApprovedTo());
        entity.setApprovedDays(dto.getApprovedDays());

        entity.setApprovedPaidDays(
                dto.getApprovedPaidDays() != null ? dto.getApprovedPaidDays() : 0.0
        );
        entity.setApprovedUnpaidDays(
                dto.getApprovedUnpaidDays() != null ? dto.getApprovedUnpaidDays() : 0.0
        );

        entity.setRejected(dto.isRejected());
        entity.setComment(dto.getComment());
        entity.setApprovedAt(dto.getApprovedAt());
        entity.setResultingStatus(dto.getResultingStatus());
        LeaveRequest request = new LeaveRequest();
        request.setId(dto.getLeaveRequestId());
        entity.setLeaveRequest(request);

        return entity;
    }

    public static LeaveRequest toLeaveRequestEntity(
            LeaveRequestDto dto,
            Employee employee
    ) {
        if (dto == null) {
            return null;
        }

        LeaveRequest entity = new LeaveRequest();

        entity.setId(dto.getId());
        entity.setEmployee(employee);          // REQUIRED for deduction logic
        entity.setLeaveType(dto.getLeaveType());

        entity.setFromDate(dto.getFromDate());
        entity.setToDate(dto.getToDate());
        entity.setRequestedDays(dto.getRequestedDays());
        entity.setReason(dto.getReason());

        entity.setStatus(dto.getStatus());
        entity.setRequestedAt(dto.getRequestedAt());
        entity.setLeaveDuration(dto.getLeaveDuration());

        // approvals are intentionally NOT mapped here
        // because:
        // 1. deduction logic does not depend on them
        // 2. avoids accidental cascade persist/update issues

        return entity;
    }


    /*
     * It Maps EmployeeLeaveBalance to EmployeeLeaveBalanceDto
     */
    public static EmployeeLeaveBalanceDto EmployeeLeaveBalanceToDto(EmployeeLeaveBalance balance) {
        EmployeeLeaveBalanceDto dto = new EmployeeLeaveBalanceDto();
        dto.setLeaveType(balance.getLeaveType());
        dto.setYear(balance.getYear());
        dto.setAllocatedDays(balance.getAllocatedDays());
        dto.setUsedDays(balance.getUsedDays());
        dto.setRemainingDays(balance.getRemainingDays());
        return dto;
    }

    /*
     * It Maps Salary Slip to SalarySlipDto
     */
    public static SalarySlipDto SalarySlipToDto(SalarySlip slip) {
        SalarySlipDto dto = new SalarySlipDto();
        dto.setId(slip.getId());
        dto.setEmployeeId(slip.getEmployee().getId());
        dto.setYear(slip.getYear());
        dto.setMonth(slip.getMonth());
        dto.setPaidLeaveDays(slip.getPaidLeaveDays());
        dto.setUnpaidLeaveDays(slip.getUnpaidLeaveDays());
        dto.setPfEmployee(slip.getPfEmployee());
        dto.setPfEmployer(slip.getPfEmployer());
        dto.setProfessionalTax(slip.getProfessionalTax());
        dto.setDeduction(slip.getDeductions());
        dto.setNetSalary(slip.getNetSalary());
        dto.setGeneratedAt(slip.getGeneratedAt());
        dto.setLeaveRequests(slip.getLeaveRequests().stream().map(Mapper::LeaveRequestToMinimal).toList());
        dto.setBaseSalary(slip.getBaseSalary());
        dto.setTotalEarning(slip.getTotalEarning());
        dto.setPaidLeaveEncashmentAmount(slip.getPaidLeaveEncashmentAmount());
        dto.setPaidLeaveEncashmentDays(slip.getPaidLeaveEncashmentDays());
        return dto;
    }

    /*
     * It maps LeaveRequest object into LeaveRequestMinimalDto
     * */
    public static LeaveRequestMinimalDto LeaveRequestToMinimal(LeaveRequest request) {
        LeaveRequestMinimalDto dto = new LeaveRequestMinimalDto();
        dto.setId(request.getId());
        dto.setLeaveType(request.getLeaveType());
        dto.setFromDate(request.getFromDate());
        dto.setToDate(request.getToDate());
        dto.setApprovedDays(request.getApprovedDays());
        dto.setLeaveType(request.getLeaveType());
        return dto;
    }

    /*
     * This is the method to convert Employee to EmployeeDto
     * */

    public static EmployeeDto EmployeeToDto(Employee employee) {
        EmployeeDto dto = new EmployeeDto();
        dto.setId(employee.getId());
        dto.setFirstName(employee.getFirstName());
        dto.setLastName(employee.getLastName());
        dto.setEmail(employee.getEmail());
        dto.setPhone(employee.getPhone());
//        dto.setProfilePhoto(employee.getProfilePhoto());
        dto.setActive(employee.isActive());
        dto.setDepartment(employee.getDepartment());
        dto.setDesignation(employee.getDesignation());
        dto.setEmployeeCode(employee.getEmployeeCode());
        dto.setDateOfJoining(employee.getDateOfJoining());
        dto.setDateOfBirth(employee.getDateOfBirth());
        dto.setGender(employee.getGender());
        dto.setBaseSalary(employee.getBaseSalary());
        dto.setRole(employee.getRole());
        dto.setAddress(addressToDto(employee.getAddress()));
        dto.setManagerDto(EmployeeToManagerDto(employee.getManager()));
        dto.setSubordinates(employee.getSubordinates().stream().map(Mapper::EmployeeToSubordinatorDto).toList());
        dto.setEmergencyContact(employee.getEmergencyContacts().stream().map(Mapper::ContactToDto).toList());
        return dto;
    }

    public static EmployeeResponseDto EmployeeToResponseDto(Employee employee) {
        EmployeeResponseDto dto = new EmployeeResponseDto();
        dto.setId(employee.getId());
        dto.setFirstName(employee.getFirstName());
        dto.setLastName(employee.getLastName());
        dto.setEmail(employee.getEmail());
        dto.setPhone(employee.getPhone());
//        dto.setProfilePhoto(employee.getProfilePhoto());
        dto.setActive(employee.isActive());
        dto.setDepartment(employee.getDepartment());
        dto.setDesignation(employee.getDesignation());
        dto.setEmployeeCode(employee.getEmployeeCode());
        dto.setDateOfJoining(employee.getDateOfJoining());
        dto.setDateOfBirth(employee.getDateOfBirth());
        dto.setGender(employee.getGender());
        dto.setBaseSalary(employee.getBaseSalary());
        dto.setRole(employee.getRole());
        dto.setAddress(addressToDto(employee.getAddress()));
        dto.setManager(EmployeeToManagerDto(employee.getManager()));
        dto.setSubordinates(employee.getSubordinates().stream().map(Mapper::EmployeeToSubordinatorDto).toList());
        dto.setEmergencyContact(employee.getEmergencyContacts().stream().map(Mapper::ContactToDto).toList());
        return dto;
    }

    // ---------------- Helper Methods ----------------

    /*
     * This is the helper method to convert Address to AddressDto. It will be use in EmployeeToDto method
     * */
    private static AddressDto addressToDto(Address address) {
        AddressDto dto = new AddressDto();
        dto.setStreet(address.getStreet());
        dto.setCity(address.getCity());
        dto.setState(address.getState());
        dto.setPincode(address.getPincode());
        dto.setCountry(address.getCountry());
        return dto;
    }

    /*
     * This is the helper method to convert Address to AddressDto. It will be use in EmployeeToDto method
     * */
    private static ManagerDto EmployeeToManagerDto(Employee employee) {
        if (employee == null) return null;

        ManagerDto dto = new ManagerDto();
        dto.setId(employee.getId());
        dto.setFirstName(employee.getFirstName());
        dto.setLastName(employee.getLastName());
        dto.setEmployeeCode(employee.getEmployeeCode());
        dto.setPhone(employee.getPhone());
        return dto;
    }

    private static EmergencyContactDto ContactToDto(EmergencyContact entity) {
        EmergencyContactDto dto = new EmergencyContactDto();
        dto.setName(entity.getName());
        dto.setPhone(entity.getPhone());
        dto.setRelationship(entity.getRelationship());
        return dto;
    }

//    private

    /*
     * This is the helper method to convert Address to AddressDto. It will be use in EmployeeToDto method
     * */
    private static SubordinateDto EmployeeToSubordinatorDto(Employee employee) {
        if (employee == null) return null;

        SubordinateDto dto = new SubordinateDto();
        dto.setId(employee.getId());
        dto.setFirstName(employee.getFirstName());
        dto.setLastName(employee.getLastName());
        dto.setEmployeeCode(employee.getEmployeeCode());
        dto.setPhone(employee.getPhone());
        return dto;
    }


    /*
     * This method is used to convert incoming EmployeeDto to Employee Entity.
     * */
    public static Employee dtoToEmployee(EmployeeDto dto, Employee manager) {
        Employee employee = new Employee();

        employee.setFirstName(dto.getFirstName());
        employee.setLastName(dto.getLastName());
        employee.setEmail(dto.getEmail());
        employee.setPhone(dto.getPhone());

        employee.setPasswordHash(dto.getPasswordHash());
        employee.setActive(true);

        // Handle profile photo: if null, set empty string
//        employee.setProfilePhoto(dto.getProfilePhoto() != null ? dto.getProfilePhoto() : "");

        employee.setDepartment(dto.getDepartment());
        employee.setDesignation(dto.getDesignation());
        employee.setEmployeeCode(dto.getEmployeeCode());

        // Dates
        employee.setDateOfJoining(dto.getDateOfJoining() != null ? dto.getDateOfJoining() : LocalDate.now());
        employee.setDateOfBirth(dto.getDateOfBirth());

        employee.setGender(dto.getGender());
        employee.setBaseSalary(dto.getBaseSalary());

        // Roles
        if (dto.getRole() != null) {
            employee.setRole(new HashSet<>(dto.getRole()));
        } else {
            employee.setRole(new HashSet<>());
        }

        // Address
        employee.setAddress(dto.getAddress() != null ? dtoToAddress(dto.getAddress()) : null);

        if (manager != null) {
            manager.addSubordinates(employee);
            // Manager
            employee.setManager(manager);
        }


        // Subordinates
        if (dto.getSubordinates() != null) {
            List<Employee> subs = dto.getSubordinates().stream()
                    .map(Mapper::subordinateDtoToEmployee)
                    .toList();
            employee.setSubordinates(subs);
        } else {
            employee.setSubordinates(new ArrayList<>());
        }

        if (dto.getEmergencyContact() != null) {
            List<EmergencyContact> contacts = dto.getEmergencyContact()
                    .stream()
                    .map(contactDto -> {
                        EmergencyContact contact = contactDtoToEntity(contactDto);
                        contact.setEmployee(employee); // 🔥 CRITICAL LINE
                        return contact;
                    })
                    .toList();

            employee.setEmergencyContacts(contacts);
        } else {
            employee.setEmergencyContacts(new ArrayList<>());
        }

        return employee;
    }

    private static ManagerDto managerToDto(Employee manager) {
        ManagerDto dto = new ManagerDto();
        dto.setId(manager.getId());
        dto.setPhone(manager.getPhone());
        dto.setFirstName(manager.getFirstName());
        dto.setLastName(manager.getLastName());
        dto.setEmployeeCode(manager.getEmployeeCode());
        return dto;
    }

// ---------------- Helper Methods ----------------

    private static Address dtoToAddress(AddressDto dto) {
        if (dto == null) return null;
        Address address = new Address();
        address.setStreet(dto.getStreet());
        address.setCity(dto.getCity());
        address.setState(dto.getState());
        address.setPincode(dto.getPincode());
        address.setCountry(dto.getCountry());
        return address;
    }

    private static Employee dtoToManager(ManagerDto dto) {
        if (dto == null) return null;
        Employee manager = new Employee();
        manager.setId(dto.getId());
        manager.setFirstName(dto.getFirstName());
        manager.setLastName(dto.getLastName());
        manager.setEmployeeCode(dto.getEmployeeCode());
        manager.setPhone(dto.getPhone());
        return manager;
    }

    private static Employee subordinateDtoToEmployee(SubordinateDto dto) {
        if (dto == null) return null;
        Employee sub = new Employee();
        sub.setId(dto.getId());
        sub.setFirstName(dto.getFirstName());
        sub.setLastName(dto.getLastName());
        sub.setEmployeeCode(dto.getEmployeeCode());
        sub.setPhone(dto.getPhone());
        return sub;
    }

    private static EmergencyContact contactDtoToEntity(EmergencyContactDto dto) {
        EmergencyContact contact = new EmergencyContact();
        contact.setName(dto.getName());
        contact.setRelationship(dto.getRelationship());
        contact.setPhone(dto.getPhone());
        return contact;
    }

    public static AttendanceOverride AttendanceOverrideDtoToModal(AttendanceOverrideDto dto, Employee employee) {
        AttendanceOverride modal = new AttendanceOverride();
        modal.setDate(dto.getDate());
        modal.setEmployee(employee);
        modal.setReason(dto.getReason());
        modal.setLeaveDuration(dto.getLeaveDuration());
        return modal;
    }

    public static AttendanceOverrideDto AttendanceOverrideModalToDto(AttendanceOverride modal) {
        AttendanceOverrideDto dto = new AttendanceOverrideDto();
        dto.setReason(modal.getReason());
        dto.setDate(modal.getDate());
        dto.setEmpId(modal.getEmployee().getId());
        dto.setLeaveDuration(modal.getLeaveDuration());
        return dto;
    }
}
