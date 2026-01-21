package com.Backend.Management.App.service;

import com.Backend.Management.App.dto.LoginDto;
import com.Backend.Management.App.dto.LoginResponseDto;
import com.Backend.Management.App.exception.EmployeeNotFoundException;
import com.Backend.Management.App.exception.InvalidEmailPasswordException;
import com.Backend.Management.App.model.Employee;
import com.Backend.Management.App.model.Role;
import com.Backend.Management.App.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private EmployeeRepository repo;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager manager;

    @InjectMocks
    private AuthService service;

    private LoginDto loginDto;
    private Employee employee;

    @BeforeEach
    void setUp() {
        loginDto = new LoginDto("test@mail.com", "password");

        employee = new Employee();
        employee.setId(1L);
        employee.setFirstName("John");
        employee.setLastName("Doe");
        employee.setEmail("test@mail.com");
        employee.setRole(Set.of(Role.EMPLOYEE));
    }

    // =========================================================
    // verify
    // =========================================================

    @Nested
    class VerifyTests {

        @Test
        void shouldLoginSuccessfully_whenCredentialsAreValid() {
            Authentication authentication = mock(Authentication.class);

            when(manager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(authentication);
            when(authentication.isAuthenticated()).thenReturn(true);
            when(repo.findByEmail(loginDto.getEmail()))
                    .thenReturn(Optional.of(employee));
            when(jwtService.generateToken(loginDto.getEmail(), employee.getRole()))
                    .thenReturn("jwt-token");

            LoginResponseDto response = service.verify(loginDto);

            assertNotNull(response);
            assertEquals(employee.getId(), response.getId());
            assertEquals("John Doe", response.getName());
            assertEquals("test@mail.com", response.getEmail());
            assertEquals(Set.of(Role.EMPLOYEE), response.getRole());
            assertEquals("jwt-token", response.getToken());

            verify(manager).authenticate(any(UsernamePasswordAuthenticationToken.class));
            verify(jwtService).generateToken(loginDto.getEmail(), employee.getRole());
        }

        @Test
        void shouldThrowInvalidEmailPasswordException_whenAuthenticationFails() {
            when(manager.authenticate(any()))
                    .thenThrow(BadCredentialsException.class);

            assertThrows(InvalidEmailPasswordException.class,
                    () -> service.verify(loginDto));
        }

        @Test
        void shouldThrowInvalidEmailPasswordException_whenAuthenticationIsNotAuthenticated() {
            Authentication authentication = mock(Authentication.class);

            when(manager.authenticate(any()))
                    .thenReturn(authentication);
            when(authentication.isAuthenticated()).thenReturn(false);

            assertThrows(InvalidEmailPasswordException.class,
                    () -> service.verify(loginDto));
        }

        @Test
        void shouldThrowEmployeeNotFoundException_whenEmployeeDoesNotExist() {
            Authentication authentication = mock(Authentication.class);

            when(manager.authenticate(any()))
                    .thenReturn(authentication);
            when(authentication.isAuthenticated()).thenReturn(true);
            when(repo.findByEmail(loginDto.getEmail()))
                    .thenReturn(Optional.empty());

            assertThrows(EmployeeNotFoundException.class,
                    () -> service.verify(loginDto));
        }

        @Test
        void shouldThrowInvalidEmailPasswordException_whenInternalAuthServiceExceptionOccurs() {
            when(manager.authenticate(any()))
                    .thenThrow(InternalAuthenticationServiceException.class);

            assertThrows(InvalidEmailPasswordException.class,
                    () -> service.verify(loginDto));
        }
    }
}
