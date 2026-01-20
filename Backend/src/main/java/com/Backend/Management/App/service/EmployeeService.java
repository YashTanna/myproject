package com.Backend.Management.App.service;

import com.Backend.Management.App.configurer.Mapper;
import com.Backend.Management.App.dto.*;
import com.Backend.Management.App.exception.BadRequestException;
import com.Backend.Management.App.exception.EmployeeNotFoundException;
import com.Backend.Management.App.exception.PasswordNotCorrectException;
import com.Backend.Management.App.model.Employee;
import com.Backend.Management.App.model.Role;
import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.service.helper.EmployeeProfileUpdater;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {


    private final EmployeeRepository repo;

    private final EmployeeLeaveBalanceService service;

    private final BCryptPasswordEncoder encoder;

    public EmployeeService(EmployeeRepository repo, EmployeeLeaveBalanceService service, BCryptPasswordEncoder encoder) {
        this.repo = repo;
        this.service = service;
        this.encoder = encoder;
    }

    public Long getIdByEmail(String email) {
        return repo.findEmployeeIdByEmail(email).orElseThrow(() -> new EmployeeNotFoundException(email));
    }

    @Transactional
    public EmployeeDto createEmployee(EmployeeDto employee) {

        System.out.println("EmployeeDto " + employee);

        Employee manager = Optional.ofNullable(employee.getManagerDto())
                .map(dto -> repo.findById(dto.getId())
                        .orElseThrow(() -> new EmployeeNotFoundException(dto.getId())))
                .orElse(null);
        Employee employee1 = Mapper.dtoToEmployee(employee, manager);
        System.out.println("Employee " + employee1);
        Employee saved = repo.saveAndFlush(employee1);

        LocalDate today = LocalDate.now();

        service.createByEmployeeId(null, saved.getId(), today.getYear());
        return Mapper.EmployeeToDto(saved);
    }

    public EmployeeDto findEmployeeById(Long empId) {
        Employee emp = repo.findById(empId).orElseThrow(() -> new EmployeeNotFoundException(empId));
        return Mapper.EmployeeToDto(emp);
    }

    @Transactional(readOnly = true)
    public EmployeeDto findEmployeeByEmail(String email) {
        Employee emp = repo.findByEmail(email).orElseThrow(() -> new EmployeeNotFoundException(email));
        return Mapper.EmployeeToDto(emp);
    }

    @Transactional
    public EmployeeDto deleteEmployee(Long empId) {
        Employee emp = repo.findById(empId).orElseThrow(() -> new EmployeeNotFoundException(empId));
        repo.delete(emp);
        return Mapper.EmployeeToDto(emp);
    }

    @Transactional(readOnly = true)
    public List<EmployeeMinimalView> getAllMinimal() {
        return repo.findAllBy();
    }


    @Transactional(readOnly = true)
    public EmployeeDto getEmployeeFullDetail(Long empId) {
        Employee employee = repo.findEmployeeFullById(empId);
        if (employee == null)
            throw new EmployeeNotFoundException(empId);
        return Mapper.EmployeeToDto(employee);
    }

    @Transactional
    public EmployeeDto updateMyProfile(Long empId, UpdateMyProfile dto) {

        Employee employee = repo.findById(empId)
                .orElseThrow(() -> new EmployeeNotFoundException(empId));

        // 🔐 Business rule: phone uniqueness
        if (dto.getPhone() != null && !dto.getPhone().equals(employee.getPhone())) {
            if (repo.existsByPhone(dto.getPhone())) {
                throw new BadRequestException("Phone number already in use.");
            }
            employee.setPhone(dto.getPhone());
        }

        // 🔄 Mapping logic delegated
        EmployeeProfileUpdater updater = new EmployeeProfileUpdater();
        updater.apply(employee, dto);

        Employee saved = repo.save(employee);
        return Mapper.EmployeeToDto(saved);
    }

//    @Transactional
//    public EmployeeDto updateMyProfile(Long empId, UpdateMyProfile dto) {
//        Employee employee = repo.findById(empId).orElseThrow();
//
//        if (dto.getFirstName() != null) {
//            employee.setFirstName(dto.getFirstName());
//        }
//
//        if (dto.getLastName() != null) {
//            employee.setLastName(dto.getLastName());
//        }
//
//        if (dto.getProfilePhoto() != null) {
//            employee.setProfilePhoto(dto.getProfilePhoto());
//        }
//
//        if (dto.getDateOfBirth() != null) {
//            employee.setDateOfBirth(dto.getDateOfBirth());
//        }
//
//        if (dto.getPhone() != null && !dto.getPhone().equals(employee.getPhone())) {
//            if (repo.existsByPhone(dto.getPhone())) {
//                throw new com.Backend.Management.App.exception.BadRequestException("Phone number already in use.");
//            }
//
//            employee.setPhone(dto.getPhone());
//        }
//
//        if (dto.getAddress() != null) {
//            updateAddress(employee.getAddress(), dto.getAddress());
//        }
//
//        if (dto.getEmergencyContacts() != null) {
//            employee.getEmergencyContacts().clear();
//
//            for (EmergencyContactDto dto1 : dto.getEmergencyContacts()) {
//                EmergencyContact contact = new EmergencyContact();
//                contact.setName(dto1.getName());
//                contact.setPhone(dto1.getPhone());
//                contact.setRelationship(dto1.getRelationship());
//                contact.setEmployee(employee);
//
//                employee.getEmergencyContacts().add(contact);
//            }
//        }
//
//        Employee saved = repo.save(employee);
//
//        return Mapper.EmployeeToDto(saved);
//    }
//
//    private void updateAddress(Address address, AddressDto dto) {
//        if (dto.getStreet() != null)
//            address.setStreet(dto.getStreet());
//
//        if (dto.getCity() != null)
//            address.setCity(dto.getCity());
//
//        if (dto.getState() != null)
//            address.setState(dto.getState());
//
//        if (dto.getPincode() != null)
//            address.setPincode(dto.getPincode());
//    }

//    @Transactional
//    public void addRoleToEmployee(Long empId, Role role) {
//        Employee emp = repo.findById(empId).orElseThrow(() -> new EmployeeNotFoundException(empId));
//        emp.getRole().add(role);
//        repo.save(emp);
//    }
//
//    public void removeRole(Long empId, Role role) {
//        Employee employee = repo.findById(empId).orElseThrow(() -> new EmployeeNotFoundException(empId));
//        employee.getRole().remove(role);
//        repo.save(employee);
//    }
//
//    public Set<Role> getEmployeeRoles(Long empId) {
//        Employee emp = repo.findById(empId).orElseThrow(() -> new EmployeeNotFoundException(empId));
//        return emp.getRole();
//    }
//
//    public List<EmployeeDto> getEmployeeByDepartment(String dep) {
//        List<Employee> employees = repo.findByDepartment(dep);
//        return employees.stream().map(Mapper::EmployeeToDto).toList();
//    }
//
//    public Double getBaseSalary(Long empId) {
//        Employee emp = repo.findById(empId).orElseThrow(() -> new EmployeeNotFoundException(empId));
//        return emp.getBaseSalary();
//    }

    @Transactional
    public void updatePassword(Long empId, ChangePasswordDto dto) throws BadRequestException {
        Employee employee = repo.findById(empId).orElseThrow(() -> new EmployeeNotFoundException(empId));
        String password = employee.getPasswordHash();

        if (!encoder.matches(dto.getCurrentPassword(), password)) {
            throw new PasswordNotCorrectException("You entered wrong current password");
        }

        if (dto.getCurrentPassword().equals(dto.getNewPassword())) {
            throw new BadRequestException(
                    "New password can not be same as current password"
            );
        }


        String newPasswordHash = encoder.encode(dto.getNewPassword());

        employee.setPasswordHash(newPasswordHash);
        repo.save(employee);
    }

    @Transactional
    public List<ManagerDto> getAllManager() {
        return repo.findManagersByRole(Role.MANAGER);
    }

    @Transactional
    public List<SubordinateDto> getAllSubordinators(Long empId) {
        return repo.findSubordinators(empId);
    }

//    public Employee getEmployeeFromAuth(Authentication auth) {
//        String email = auth.getName();
//        return repo.findByEmail(email).orElseThrow(() -> new EmployeeNotFoundException(email));
//    }

}
