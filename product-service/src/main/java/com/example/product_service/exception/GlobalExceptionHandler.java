package com.example.product_service.exception;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;



@RestControllerAdvice
public class GlobalExceptionHandler {



    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleProductNotFound(
            ProductNotFoundException exception
    ) {


        Map<String, Object> response = new HashMap<>();


        response.put("timestamp", LocalDateTime.now());
        response.put("message", exception.getMessage());
        response.put("status", HttpStatus.NOT_FOUND.value());


        return new ResponseEntity<>(
                response,
                HttpStatus.NOT_FOUND
        );
    }




    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(
            Exception exception
    ) {


        Map<String, Object> response = new HashMap<>();


        response.put("timestamp", LocalDateTime.now());
        response.put("message", exception.getMessage());
        response.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());


        return new ResponseEntity<>(
                response,
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
}