package com.Backend.Management.App.exception;
import jakarta.validation.ConstraintViolationException;
import org.hibernate.LazyInitializationException;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EmployeeNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEmployeeNotFoundException(EmployeeNotFoundException exc){
        return new ResponseEntity<>(new ErrorResponse(HttpStatus.NOT_FOUND,"Not Found : "+exc.getMessage()),HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(InvalidEmailPasswordException.class)
    public ResponseEntity<ErrorResponse> handleInvalidEmailPasswordException(InvalidEmailPasswordException exc){
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse(HttpStatus.UNAUTHORIZED,"Validation Failed: : " + exc.getMessage()));
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequestException(BadRequestException exc){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(HttpStatus.BAD_REQUEST,"Bad Request : "+exc.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException exc){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(HttpStatus.BAD_REQUEST,exc.getMessage()));
    }

    @ExceptionHandler(LeaveRequestNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleLeaveRequestNotFoundException(LeaveRequestNotFoundException exc){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(HttpStatus.NOT_FOUND,"Not Found : "+exc.getMessage()));
    }

    @ExceptionHandler(SalarySlipNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleSalarySlipNotFoundException(SalarySlipNotFoundException exc){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(HttpStatus.NOT_FOUND,"Not Found : "+exc.getMessage()));
    }

    @ExceptionHandler(PasswordNotCorrectException.class)
    public ResponseEntity<ErrorResponse> handlePasswordNotCorrectException(PasswordNotCorrectException e){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(HttpStatus.BAD_REQUEST,"Incorrect Password : "+e.getMessage()));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException e){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(HttpStatus.BAD_REQUEST,e.getMessage()));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentialsException(BadCredentialsException e){
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse(HttpStatus.UNAUTHORIZED,"Invalid email or password."));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<String> handleAccessDenied(AccessDeniedException ex) {
        System.out.println("\n!!!!! ACCESS DENIED EXCEPTION !!!!!");
        System.out.println("Message: " + ex.getMessage());
        ex.printStackTrace();
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body("Access Denied: " + ex.getMessage());
    }

    /*
    * This is the general Exception handler which will handle all the exception occurs by the bean validator.
    * */

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseForValidation> handleMethodArgumentNotValidException(MethodArgumentNotValidException exc){
        Map<String,String> errorMap = new HashMap<>();
        exc.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError)error).getField();
            String message = error.getDefaultMessage();
            errorMap.put(fieldName,message);
        });

        return new ResponseEntity<>(new ErrorResponseForValidation(HttpStatus.BAD_REQUEST,errorMap),HttpStatus.BAD_REQUEST);
    }

    /*
    * This two Exception handler are the Security handler which will make task easy to debug if any exception occurs during authentication.
    * */

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGeneral(Exception ex) {
        System.out.println("\n!!!!! GENERAL EXCEPTION !!!!!");
        System.out.println("Type: " + ex.getClass().getName());
        System.out.println("Message: " + ex.getMessage());
        ex.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + ex.getMessage());
    }

    /*
    * This is some of the database exception handler which need to further eveluate after a while.
    * */

    // 1. Handles Data Integrity (Constraint Violations) - YOUR CURRENT METHOD
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        // ... (Your current logic is good for unique/foreign keys)

        String message = "Duplicate data violation";

        Throwable cause = ex;

        while(cause.getCause() != null){
            cause = cause.getCause();
        }

        String dbMessage = cause.getMessage().toLowerCase();
        System.out.println("Row DB message : "+dbMessage);

        if(dbMessage.contains("email")){
            message = "Email already exists";
        }else if(dbMessage.contains("phone")){
            message = "Phone number already exists";
        }else if (dbMessage.contains("employee_code") || dbMessage.contains("employeecode")){
            message = "Employee code already exists";
        }


        return ResponseEntity
                .status(HttpStatus.CONFLICT) // 409
                .body(new ErrorResponse(HttpStatus.CONFLICT,message));
    }

    // 2. Handles Lazy Initialization (Crucial for JPA/Hibernate)
    @ExceptionHandler(LazyInitializationException.class)
    public ResponseEntity<ErrorResponse> handleLazyInitialization(LazyInitializationException ex) {
        // This is a sign of incorrect code/transaction boundary, often hidden from users.
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR) // 500
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR,"An internal data processing error occurred."));
    }

    // 3. Handles Unavailable Resources (Database Down/Connection Issues)
    @ExceptionHandler(DataAccessResourceFailureException.class)
    public ResponseEntity<ErrorResponse> handleResourceFailure(DataAccessResourceFailureException ex) {
        // A clear indication the DB is unavailable.
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE) // 503
                .body(new ErrorResponse(HttpStatus.SERVICE_UNAVAILABLE,"Database connection error. Please try again later."));
    }

    // 4. Catches ALL other Spring Data access exceptions (The catch-all for DB issues)
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> handleDataAccessException(DataAccessException ex) {
        // Logs the exception for debugging but returns a generic error to the client.
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR) // 500
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR,"An unexpected database error occurred."));
    }

}
