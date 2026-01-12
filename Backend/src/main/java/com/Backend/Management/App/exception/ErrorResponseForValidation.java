package com.Backend.Management.App.exception;

import lombok.Data;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class ErrorResponseForValidation {

    private int status;
    private String error;
    private LocalDateTime timeStamp;
    Map<String,String> errorMessages;

    public ErrorResponseForValidation(HttpStatus status, Map<String,String> message){
        this.timeStamp = LocalDateTime.now();
        this.status = status.value();
        this.error = status.getReasonPhrase();
        this.errorMessages = message;
    }

}
