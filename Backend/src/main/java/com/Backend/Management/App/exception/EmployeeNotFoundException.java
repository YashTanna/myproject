package com.Backend.Management.App.exception;

public class EmployeeNotFoundException extends RuntimeException{
    public EmployeeNotFoundException(Long id){
        super(String.format("Employee with id %d does not exist",id));
    }

    public EmployeeNotFoundException(String email){
        super(String.format("Employee with email %s does not exist",email));
    }
}
