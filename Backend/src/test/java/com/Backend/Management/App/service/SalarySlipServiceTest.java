package com.Backend.Management.App.service;

import com.Backend.Management.App.dto.SalarySlipDto;
import com.Backend.Management.App.exception.EmployeeNotFoundException;
import com.Backend.Management.App.model.*;
import com.Backend.Management.App.repository.EmployeeLeaveBalanceRepository;
import com.Backend.Management.App.repository.EmployeeRepository;
import com.Backend.Management.App.repository.LeaveRequestRepository;
import com.Backend.Management.App.repository.SalarySlipRepository;
import org.apache.coyote.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SalarySlipServiceTest {

    @Mock
    private SalarySlipRepository repo;
    @Mock
    private EmployeeRepository repoEmp;
    @Mock
    private EmployeeLeaveBalanceRepository repoBalance;
    @Mock
    private LeaveRequestRepository repoLeave;
    @Mock
    private ModelMapper mapper;

    @InjectMocks
    private SalarySlipService service;

    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setId(1L);
        employee.setBaseSalary(30000.0);
    }

    // ======================================================================
    // generateSalarySlip
    // ======================================================================

    @Nested
    class GenerateSalarySlipTests {

        @Test
        void shouldThrowException_whenEmployeeAndIdBothNull() {
            assertThrows(IllegalArgumentException.class,
                    () -> service.generateSalarySlip(null, null, 2026, 1));
        }

        @Test
        void shouldThrowEmployeeNotFound_whenEmployeeNullAndIdNotFound() {
            when(repoEmp.findById(1L)).thenReturn(Optional.empty());

            assertThrows(EmployeeNotFoundException.class,
                    () -> service.generateSalarySlip(null, 1L, 2026, 1));
        }

        @Test
        void shouldThrowBadRequest_whenSalarySlipAlreadyExists() {
            when(repo.findByEmployee_IdAndYearAndMonth(1L, 2026, 1))
                    .thenReturn(Optional.of(new SalarySlip()));

            assertThrows(BadRequestException.class,
                    () -> service.generateSalarySlip(employee, null, 2026, 1));
        }

        @Test
        void shouldGenerateSalarySlip_withoutAnyLeaves() throws Exception {
            when(repo.findByEmployee_IdAndYearAndMonth(1L, 2026, 1))
                    .thenReturn(Optional.empty());
            when(repoLeave.findLeavesForMonth(1L, 2026, 1))
                    .thenReturn(List.of());

            SalarySlipDto dto =
                    service.generateSalarySlip(employee, null, 2026, 1);

            assertNotNull(dto);
            verify(repo).save(any(SalarySlip.class));
        }

        @Test
        void shouldCalculateUnpaidLeaveDeductionCorrectly() throws Exception {
            LeaveRequest unpaid = new LeaveRequest();
            unpaid.setLeaveType(LeaveType.LWP);
            unpaid.setStatus(LeaveStatus.APPROVED);
            unpaid.setFromDate(LocalDate.of(2026, 1, 10));
            unpaid.setToDate(LocalDate.of(2026, 1, 12)); // 3 days

            when(repo.findByEmployee_IdAndYearAndMonth(1L, 2026, 1))
                    .thenReturn(Optional.empty());
            when(repoLeave.findLeavesForMonth(1L, 2026, 1))
                    .thenReturn(List.of(unpaid));

            SalarySlipDto dto =
                    service.generateSalarySlip(employee, null, 2026, 1);

            double perDay = 30000.0 / 30;
            double pfEmployee = 30000.0 * 0.12;
            double professionalTax = 200.0;
            assertEquals(30000 - (3 * perDay) - pfEmployee - professionalTax, dto.getNetSalary());
        }

        @Test
        void shouldIgnoreRejectedAndCancelledLeaves() throws Exception {
            LeaveRequest rejected = new LeaveRequest();
            rejected.setStatus(LeaveStatus.REJECTED);

            LeaveRequest cancelled = new LeaveRequest();
            cancelled.setStatus(LeaveStatus.CANCELLED);

            when(repo.findByEmployee_IdAndYearAndMonth(1L, 2026, 1))
                    .thenReturn(Optional.empty());
            when(repoLeave.findLeavesForMonth(1L, 2026, 1))
                    .thenReturn(List.of(rejected, cancelled));

            SalarySlipDto dto =
                    service.generateSalarySlip(employee, null, 2026, 1);

            double pfEmployee = 30000.0 * 0.12;
            double professionalTax = 200.0;
            assertEquals(30000.0 - pfEmployee - professionalTax, dto.getNetSalary());
        }

        @Test
        void shouldApplyPaidLeaveEncashment_inDecember() throws Exception {
            when(repo.findByEmployee_IdAndYearAndMonth(1L, 2026, 12))
                    .thenReturn(Optional.empty());
            when(repoLeave.findLeavesForMonth(1L, 2026, 12))
                    .thenReturn(List.of());
            when(repoBalance.getRemainingPaidLeave(
                    1L, 2026, List.of(LeaveType.CL, LeaveType.SL)))
                    .thenReturn(5.0);

            SalarySlipDto dto =
                    service.generateSalarySlip(employee, null, 2026, 12);

            double perDay = 30000.0 / 30;
            double pfEmployee = 30000.0 * 0.12;
            double professionalTax = 200.0;
            assertEquals(30000 + (5 * perDay) - pfEmployee - professionalTax, dto.getNetSalary());
        }
    }

    // ======================================================================
    // calculateLeaveDaysInMonth
    // ======================================================================

    @Nested
    class CalculateLeaveDaysInMonthTests {

        @Test
        void shouldCalculateLeaveWithinSameMonth() {
            LeaveRequest lr = new LeaveRequest();
            lr.setFromDate(LocalDate.of(2026, 1, 10));
            lr.setToDate(LocalDate.of(2026, 1, 12));

            assertEquals(3,
                    service.calculateLeaveDaysInMonth(lr, 2026, 1));
        }

        @Test
        void shouldCalculateLeaveSpanningPreviousMonth() {
            LeaveRequest lr = new LeaveRequest();
            lr.setFromDate(LocalDate.of(2025, 12, 29));
            lr.setToDate(LocalDate.of(2026, 1, 3));

            assertEquals(3,
                    service.calculateLeaveDaysInMonth(lr, 2026, 1));
        }

        @Test
        void shouldCalculateLeaveSpanningNextMonth() {
            LeaveRequest lr = new LeaveRequest();
            lr.setFromDate(LocalDate.of(2026, 1, 29));
            lr.setToDate(LocalDate.of(2026, 2, 3));

            assertEquals(3,
                    service.calculateLeaveDaysInMonth(lr, 2026, 1));
        }
    }

    // ======================================================================
    // deleteSalarySlip
    // ======================================================================

    @Nested
    class DeleteSalarySlipTests {

        @Test
        void shouldDeleteSalarySlipById() {
            service.deleteSalarySlip(10L);
            verify(repo).deleteById(10L);
        }
    }

    // ======================================================================
    // getSalarySlipFromId
    // ======================================================================

    @Nested
    class GetSalarySlipFromIdTests {

        @Test
        void shouldReturnEmptyList_whenNoSalarySlipFound() {
            when(repo.findByEmployee_IdOrderByYearDescMonthDesc(1L))
                    .thenReturn(List.of());

            List<SalarySlipDto> result =
                    service.getSalarySlipFromId(1L);

            assertTrue(result.isEmpty());
        }
    }
}
