package com.example.smssender.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice // Tells Spring: "Watch all controllers for errors"
public class GlobalExceptionHandler {

    @ExceptionHandler(SmsCacheException.class)
    public ResponseEntity<String> handleSmsCacheException(SmsCacheException ex) {
        // Return a 400 Bad Request with the error message
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGeneralException(Exception ex) {
        // Rule Followed: Error handling (Never expose stack traces)
        return new ResponseEntity<>("An internal error occurred. Please try again later.", 
                                    HttpStatus.INTERNAL_SERVER_ERROR);
    }
}