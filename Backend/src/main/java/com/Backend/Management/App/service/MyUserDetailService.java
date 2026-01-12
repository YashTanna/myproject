package com.Backend.Management.App.service;

import com.Backend.Management.App.exception.EmployeeNotFoundException;
import com.Backend.Management.App.model.Employee;
import com.Backend.Management.App.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MyUserDetailService implements UserDetailsService {

    private EmployeeRepository repository;

    public MyUserDetailService(EmployeeRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Employee employee = repository.findByEmail(username).orElseThrow(() -> new EmployeeNotFoundException(username));

        List<SimpleGrantedAuthority> authorities = employee.getRole().stream().map(ro -> new SimpleGrantedAuthority("ROLE_"+ro.name())).toList();

        return new User(
                employee.getEmail(),
                employee.getPasswordHash(),
                authorities
        );
    }
}
