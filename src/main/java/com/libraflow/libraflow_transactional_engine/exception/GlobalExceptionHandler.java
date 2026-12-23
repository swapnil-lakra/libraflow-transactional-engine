package com.libraflow.libraflow_transactional_engine.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(
        ResourceNotFoundException ex, HttpServletRequest request
    ){
        return build(
            HttpStatus.NOT_FOUND,
            ex.getMessage(),
            request.getRequestURI(),
            null);
    }

    @ExceptionHandler({
        BookNotAvailableException.class,
        InactiveMemberException.class,
        IllegalStateException.class
    })
    public ResponseEntity<ApiErrorResponse> handleConflict(
        RuntimeException ex, HttpServletRequest request
    ){
        return build(
            HttpStatus.CONFLICT,
            ex.getMessage(),
            request.getRequestURI(),
            null);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ApiErrorResponse> handleOptimisticLock(
        ObjectOptimisticLockingFailureException ex,
        HttpServletRequest request
    ){
        return build(
            HttpStatus.CONFLICT,
            "Concurrent modification detected on inventory; please retry",
            request.getRequestURI(),
            null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(
        MethodArgumentNotValidException ex, HttpServletRequest request
    ){
        Map<String, String> errors = new LinkedHashMap<>();
        for(FieldError fieldError : ex.getBindingResult().getFieldErrors()){
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return build(
            HttpStatus.BAD_REQUEST,
            "Validation failed",
            request.getRequestURI(),
            errors);
    }

    private ResponseEntity<ApiErrorResponse> build(
        HttpStatus status, String message, String path,
        Map<String, String> error
    ){
        ApiErrorResponse body = new ApiErrorResponse(
            Instant.now(),
            status.value(),
            status.getReasonPhrase(),
            message,
            path,
            error
        );

        return ResponseEntity.status(status).body(body);
    }
}
