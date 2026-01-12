package com.Backend.Management.App.exception;

public class SalarySlipNotFoundException extends RuntimeException{
    public SalarySlipNotFoundException(Long empId){
        super(String.format("Salary slip is yet to be generated for Employee with id : %d",empId));
    }
}
