package com.Backend.Management.App.exception;

import com.Backend.Management.App.model.LeaveType;

public class BalanceNotFoundException extends RuntimeException{
    public BalanceNotFoundException(Long empId, LeaveType type){
        super(String.format("There is no such balance available with Employee id %d and Leave type %s",empId,type.toString()));
    }
}
