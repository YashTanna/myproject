package com.Backend.Management.App.exception;

public class InvalidEmailPasswordException extends RuntimeException{
    public InvalidEmailPasswordException(String message){
        super(message);
    }
}
