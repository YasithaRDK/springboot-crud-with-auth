package com.edu.one.test.Domain.exception;

import com.edu.one.test.Application.dto.responseDto.ErrorResponseDto;
import com.edu.one.test.Application.utills.ErrorResponseBuilder;
import com.edu.one.test.Application.utills.ExceptionUtils;
import com.edu.one.test.Domain.enums.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Map;

@RestControllerAdvice
@Slf4j
@Hidden
public class GlobalExceptionHandler {

    @Autowired
    private Environment environment;

    // 1. Not found exception handler (404)
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleNotFound(
            NotFoundException ex,
            WebRequest request) {

        ErrorResponseDto error = ErrorResponseBuilder.buildErrorResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                ExceptionUtils.extractPath(request),
                ErrorCode.RESOURCE_NOT_FOUND,
                "https://api.example.com/docs/errors#not-found"
        );

        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    // 2. Validation error exception handler (400)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleValidationExceptions(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        Map<String, String> validationErrors = ExceptionUtils.extractValidationErrors(
                ex.getBindingResult()
        );

        String message = "Validation failed for " + validationErrors.size() + " field(s)";

        ErrorResponseDto error = ErrorResponseBuilder.buildValidationErrorResponse(
                request.getRequestURI(),
                validationErrors
        );

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    // 3. Duplicate resource exception handler (409)
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponseDto> handleDuplicateResourceException(
            DuplicateResourceException ex,
            HttpServletRequest request) {

        // Extract field and value from exception message
        String message = ex.getMessage();
        String field = message.contains("email") ? "email" : "phone";

        ErrorResponseDto error = ErrorResponseBuilder.buildDuplicateErrorResponse(
                request.getRequestURI(),
                field,
                message
        );

        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    // 4. Data Integrity Violation exception handler (409)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponseDto> handleDataIntegrityViolation(
            DataIntegrityViolationException ex,
            HttpServletRequest request) {

        ExceptionUtils.DuplicateInfo duplicateInfo = ExceptionUtils.extractDuplicateInfo(ex);

        ErrorResponseDto error = ErrorResponseBuilder.buildDuplicateErrorResponse(
                request.getRequestURI(),
                duplicateInfo.getField(),
                duplicateInfo.getMessage()
        );

        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    // 5.  Bad Credentials exception handler (401)
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponseDto> handleBadCredentials(
            BadCredentialsException ex,
            WebRequest request) {  // Use WebRequest

        log.warn("Authentication failed: {}", ex.getMessage());

        ErrorResponseDto error = ErrorResponseBuilder.buildErrorResponse(
                HttpStatus.UNAUTHORIZED,
                ex.getMessage(),
                ExceptionUtils.extractPath(request),  // Extract path using utility
                ErrorCode.UNAUTHORIZED,
                "https://api.example.com/docs/errors#authentication"
        );

        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDto> handleAccessDenied(
            AccessDeniedException ex,
            HttpServletRequest request) {

        log.warn("Access denied: {}", ex.getMessage());

        ErrorResponseDto error = ErrorResponseBuilder.buildErrorResponse(
                HttpStatus.FORBIDDEN,
                "You don't have permission to access this resource",
                request.getRequestURI(),
                ErrorCode.ACCESS_DENIED,
                "https://api.example.com/docs/errors#access-denied"
        );

        return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
    }

    // 6. Generic exception handler (500)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGenericException(
            Exception ex,
            HttpServletRequest request) {

        log.error("Unexpected error occurred", ex);

        boolean isDev = ExceptionUtils.isDevelopment(environment);

        ErrorResponseDto error = ErrorResponseBuilder.buildServerErrorResponse(
                request.getRequestURI(),
                ex.getMessage(),
                isDev
        );

        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
