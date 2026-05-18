package com.example.paymentapi.common.exception;

import com.example.paymentapi.common.response.ApiErrorResponse;
import com.example.paymentapi.common.response.FieldErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiErrorResponse> handleAppException(AppException ex, HttpServletRequest request) {
        return ResponseEntity.status(ex.getStatus()).body(new ApiErrorResponse(ex.getStatus().value(), ex.getCode(), ex.getMessage(), List.of(), OffsetDateTime.now(), request.getRequestURI()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        var details = ex.getBindingResult().getFieldErrors().stream().map(e -> new FieldErrorResponse(e.getField(), e.getDefaultMessage())).toList();
        return ResponseEntity.badRequest().body(new ApiErrorResponse(400, "VALIDATION_ERROR", "Invalid request", details, OffsetDateTime.now(), request.getRequestURI()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return ResponseEntity.status(403).body(new ApiErrorResponse(403, "ACCESS_DENIED", "Access denied", List.of(), OffsetDateTime.now(), request.getRequestURI()));
    }
}
