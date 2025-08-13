package com.aziz.ums_backend.util.exceptions;

import com.aziz.ums_backend.dto.ApiResponse;
import com.aziz.ums_backend.util.messages.ApiMessages;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;

@ControllerAdvice
@RestController
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handleResourceNotFound(ResourceNotFoundException ex) {
        log.error("Resource not found: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<?>> handleAccessDenied(AccessDeniedException ex) {
        log.error("Access denied: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<?>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        log.error("Validation error: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(ApiResponse.error("Validation failed", ex.getMessage()));
    }

    @ExceptionHandler(EmailInUseException.class)
    public ResponseEntity<ApiResponse<?>> handleEmailInUseExceptions(EmailInUseException ex) {
        log.error("Email exists error: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.error(ApiMessages.EMAIL_IN_USE.getMessage()));
    }

    // Invalid Exceptions

    @ExceptionHandler(InvalidPasswordException.class)
    public ResponseEntity<ApiResponse<?>> handleInvalidPasswordExceptions(InvalidPasswordException ex) {
        log.error("Invalid password error: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(ApiResponse.error(ApiMessages.INVALID_PASSWORD.getMessage()));
    }

    @ExceptionHandler(InvalidOtpException.class)
    public ResponseEntity<ApiResponse<?>> handleInvalidOtpExceptions(InvalidOtpException ex) {
        log.error("Invalid otp error: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(ApiResponse.error(ApiMessages.INVALID_OTP.getMessage()));
    }

    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<ApiResponse<?>> handleInvalidTokenExceptions(InvalidTokenException ex) {
        log.error("Invalid token error: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(ApiResponse.error(ApiMessages.INVALID_TOKEN.getMessage()));
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiResponse<?>> handleInvalidCredentialsExceptions(InvalidCredentialsException ex) {
        log.error("Invalid credentials error: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(ApiResponse.error(ApiMessages.INVALID_CREDENTIALS.getMessage()));
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponse<?>> handleUnAuthorizedExceptions(UnauthorizedException ex) {
        log.error("unauthorized error: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(ApiResponse.error(ApiMessages.UNAUTHORIZED_ERROR.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleAllExceptions(Exception ex) {
        log.error("Internal server error: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error("An unexpected error occurred"));
    }
}