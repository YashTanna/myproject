package com.Backend.Management.App.exception;

public class LeaveRequestNotFoundException extends RuntimeException{
    public LeaveRequestNotFoundException(String message){
        super(message);
    }

    public LeaveRequestNotFoundException(Long id){
        super(String.format("There is no such leave request with the id : ",id));
    }
}
