package com.gorent.gorent.exceptions;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler (UserExistsException.class)
    public ResponseEntity<Map<String, String>> handler(UserExistsException ex){
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(Map.of(
                "error", "User already exists", 
                "byEmail", String.valueOf(ex.byEmail()), 
                "byUsername", String.valueOf(ex.byUsername()),
                "temp", String.valueOf(ex.isTemp())
            ));
    }
}
