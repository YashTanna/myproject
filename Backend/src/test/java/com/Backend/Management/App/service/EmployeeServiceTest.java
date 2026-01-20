package com.Backend.Management.App.service;

import com.Backend.Management.App.configurer.Mapper;
import com.Backend.Management.App.dto.ChangePasswordDto;
import com.Backend.Management.App.dto.EmployeeDto;
import com.Backend.Management.App.dto.UpdateMyProfile;
import com.Backend.Management.App.exception.BadRequestException;
import com.Backend.Management.App.exception.EmployeeNotFoundException;
import com.Backend.Management.App.exception.PasswordNotCorrectException;
import com.Backend.Management.App.model.Address;
import com.Backend.Management.App.model.Employee;
import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.utility.EmployeeDtoTestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {

    EmployeeDto employeeDto = null;

    @Mock
    private EmployeeRepository repo;

    @Mock
    private EmployeeLeaveBalanceService service;

    private MockedStatic<Mapper> mapperMock;

    @Mock
    private BCryptPasswordEncoder encoder;

    @InjectMocks
    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        this.employeeDto = EmployeeDtoTestData.createValidEmployeeDto();
    }

    @Nested
    @DisplayName("create employee")
    class CreateEmployee {
        @Test
        void shouldCreateEmployeeSuccessfully_withoutManager() {

            //Given
            Employee mappedEmployee = new Employee();
            mappedEmployee.setId(1L);

            Employee savedEmployee = new Employee();
            savedEmployee.setId(1L);

            EmployeeDto expectedEmployee = new EmployeeDto();
            expectedEmployee.setId(1L);

            mapperMock = mockStatic(Mapper.class);

            mapperMock.when(() -> Mapper.dtoToEmployee(employeeDto, null)).thenReturn(mappedEmployee);
            mapperMock.when(() -> Mapper.EmployeeToDto(savedEmployee)).thenReturn(expectedEmployee);

            when(repo.saveAndFlush(mappedEmployee)).thenReturn(savedEmployee);

            //when

            EmployeeDto result = employeeService.createEmployee(employeeDto);

            //then

            assertNotNull(result);
            assertEquals(1L, result.getId());

            verify(repo).saveAndFlush(mappedEmployee);
            verify(service).createByEmployeeId(isNull(), eq(1L), eq(LocalDate.now().getYear()));

            mapperMock.close();
        }
    }

    @Nested
    @DisplayName("updatePassword")
    class UpdatePassword {

        @Test
        void shouldUpdatePasswordSuccessfully() {
            Long empId = 1L;

            ChangePasswordDto dto = new ChangePasswordDto();
            dto.setCurrentPassword("old123");
            dto.setNewPassword("new123");

            Employee employee = new Employee();
            employee.setId(empId);
            employee.setPasswordHash("OLD_HASH");

            when(repo.findById(empId)).thenReturn(Optional.of(employee));
            when(encoder.matches("old123", "OLD_HASH")).thenReturn(true);
            when(encoder.encode("new123")).thenReturn("NEW_HASH");

            employeeService.updatePassword(empId, dto);

            verify(encoder, times(1)).encode("new123");
            verify(repo).save(employee);
            assertEquals("NEW_HASH", employee.getPasswordHash());
        }

        @Test
        void shouldThrowException_whenEmployeeNotFound() {
            when(repo.findById(1L)).thenReturn(Optional.empty());

            assertThrows(EmployeeNotFoundException.class, () -> employeeService.updatePassword(1L, new ChangePasswordDto()));
            verify(repo).findById(1L);
            verifyNoInteractions(encoder);
            verify(repo, never()).save(any());
        }

        @Test
        void shouldThrowException_whenCurrentPasswordIncorrect() {
            Employee employee = new Employee();
            employee.setPasswordHash("OLD_HASH");

            ChangePasswordDto dto = new ChangePasswordDto();
            dto.setCurrentPassword("wrong");
            dto.setNewPassword("new123");

            when(repo.findById(1L)).thenReturn(Optional.of(employee));
            when(encoder.matches("wrong", "OLD_HASH")).thenReturn(false);

            assertThrows(PasswordNotCorrectException.class, () -> employeeService.updatePassword(1L, dto));

            verify(encoder, never()).encode(any());
            verify(repo, never()).save(any());
        }

        @Test
        void shouldThrowException_whenNewPasswordSameAsOld() {
            Employee employee = new Employee();
            employee.setPasswordHash("OLD_HASH");

            ChangePasswordDto dto = new ChangePasswordDto();
            dto.setCurrentPassword("old123");
            dto.setNewPassword("old123");

            when(repo.findById(1L)).thenReturn(Optional.of(employee));
            when(encoder.matches("old123", "OLD_HASH")).thenReturn(true);

            assertThrows(com.Backend.Management.App.exception.BadRequestException.class, () -> employeeService.updatePassword(1L, dto));

            verify(repo, never()).save(any());
        }
    }

    @Nested
    class UpdateMyProfileTests {

        @Test
        void shouldThrow_whenEmployeeNotFound() {

            when(repo.findById(1L)).thenReturn(Optional.empty());

            assertThrows(EmployeeNotFoundException.class,
                    () -> employeeService.updateMyProfile(1L, new UpdateMyProfile()));

            verify(repo).findById(1L);
            verify(repo, never()).save(any());
            verify(repo, never()).existsByPhone(any());
        }

        @Test
        void shouldSave_whenPhoneNotProvided() {

            Employee employee = validEmployee("1111");

            UpdateMyProfile dto = new UpdateMyProfile();
            dto.setFirstName("Yash");

            when(repo.findById(1L)).thenReturn(Optional.of(employee));
            when(repo.save(employee)).thenReturn(employee);

            employeeService.updateMyProfile(1L, dto);

            verify(repo).save(employee);
            verify(repo, never()).existsByPhone(any());
        }

        @Test
        void shouldSave_whenPhoneUnchanged() {

            Employee employee = validEmployee("1111");

            UpdateMyProfile dto = new UpdateMyProfile();
            dto.setPhone("1111");

            when(repo.findById(1L)).thenReturn(Optional.of(employee));
            when(repo.save(employee)).thenReturn(employee);

            employeeService.updateMyProfile(1L, dto);

            verify(repo).save(employee);
            verify(repo, never()).existsByPhone(any());
        }

        @Test
        void shouldThrow_whenPhoneAlreadyExists() {

            Employee employee = validEmployee("1111");

            UpdateMyProfile dto = new UpdateMyProfile();
            dto.setPhone("2222");

            when(repo.findById(1L)).thenReturn(Optional.of(employee));
            when(repo.existsByPhone("2222")).thenReturn(true);

            assertThrows(BadRequestException.class,
                    () -> employeeService.updateMyProfile(1L, dto));

            verify(repo, never()).save(any());
        }

        @Test
        void shouldUpdatePhone_whenPhoneIsUnique() {

            Employee employee = validEmployee("1111");

            UpdateMyProfile dto = new UpdateMyProfile();
            dto.setPhone("2222");

            when(repo.findById(1L)).thenReturn(Optional.of(employee));
            when(repo.existsByPhone("2222")).thenReturn(false);
            when(repo.save(employee)).thenReturn(employee);

            employeeService.updateMyProfile(1L, dto);

            assertEquals("2222", employee.getPhone());
            verify(repo).save(employee);
        }

        private Employee validEmployee(String phone) {
            Employee employee = new Employee();
            employee.setPhone(phone);

            // REQUIRED to avoid Mapper NPE
            employee.setAddress(new Address());

            return employee;
        }
    }
}
