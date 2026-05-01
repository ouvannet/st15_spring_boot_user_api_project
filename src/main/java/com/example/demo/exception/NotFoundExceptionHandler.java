package com.example.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class NotFoundExceptionHandler extends GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public Map<String, Object> handleNotFoundExceptions(NotFoundException ex) {
        return buildErrorResponse(createErrorMap("error", ex.getMessage()), HttpStatus.NOT_FOUND).getBody();
    }
}