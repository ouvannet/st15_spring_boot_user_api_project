package com.example.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class JsonParseExceptionHandler extends GlobalExceptionHandler {

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Map<String, Object> handleJsonParseErrors(HttpMessageNotReadableException ex) {
        String message = ex.getMostSpecificCause().getMessage();
        System.out.println("Parse error message: " + message);
        if (message.contains("Boolean")) {
            return buildErrorResponse(createErrorMap("isActive", "Active status must be true or false"), HttpStatus.BAD_REQUEST).getBody();
        } else if (message.contains("could not be parsed")) {
            return buildErrorResponse(createErrorMap("createdDate", "Created date must be in yyyy-MM-dd format"), HttpStatus.BAD_REQUEST).getBody();
        } else if (message.contains("Double") || message.contains("Integer") || message.contains("Number")) {
            return buildErrorResponse(createErrorMap("price", "Price must be a valid number"), HttpStatus.BAD_REQUEST).getBody();
        } else {
            return buildErrorResponse(createErrorMap("error", "Invalid request payload"), HttpStatus.BAD_REQUEST).getBody();
        }
    }
}