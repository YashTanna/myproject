package com.Backend.Management.App.service;

import com.Backend.Management.App.dto.LoginDto;
import com.Backend.Management.App.dto.LoginResponseDto;
import com.Backend.Management.App.exception.EmployeeNotFoundException;
import com.Backend.Management.App.exception.InvalidEmailPasswordException;
import com.Backend.Management.App.model.Employee;
import com.Backend.Management.App.repository.EmployeeRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final EmployeeRepository repo;

    private final JwtService service;

    private final AuthenticationManager manager;

    public AuthService(EmployeeRepository repo, JwtService service, AuthenticationManager manager) {
        this.repo = repo;
        this.service = service;
        this.manager = manager;
    }

    public LoginResponseDto verify(LoginDto dto){
        try
        {
            Authentication auth = manager.authenticate(new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword()));

            if (!auth.isAuthenticated()) {
                throw new InvalidEmailPasswordException("Invalid Email or Password");
            }

            Employee employee = repo.findByEmail(dto.getEmail()).orElseThrow(() -> new EmployeeNotFoundException(dto.getEmail()));
            String token = service.generateToken(dto.getEmail(), employee.getRole());

            String fullName = employee.getFirstName() + " " + employee.getLastName();
            Long id = employee.getId();


            return new LoginResponseDto(id, fullName, dto.getEmail(), employee.getRole(), token);
        }catch (BadCredentialsException | InternalAuthenticationServiceException e){
            throw new InvalidEmailPasswordException("Invalid Email or Password");
        }
    }

}
