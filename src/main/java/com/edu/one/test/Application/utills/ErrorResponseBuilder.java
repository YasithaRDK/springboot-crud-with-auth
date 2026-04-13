package com.edu.one.test.Application.utills;

import com.edu.one.test.Application.dto.responseDto.ErrorResponseDto;
import com.edu.one.test.Domain.enums.ErrorCode;
import org.springframework.http.HttpStatus;

import java.util.Map;

public class ErrorResponseBuilder {

    private ErrorResponseBuilder() {
        // Private constructor
    }

    // Basic error response
    public static ErrorResponseDto buildErrorResponse(
            HttpStatus status,
            String message,
            String path,
            ErrorCode errorCode,
            String documentation) {

        return ErrorResponseDto.builder()
                .statusCode(status.value())
                .status(status.getReasonPhrase())
                .message(message)
                .path(path)
                .errorCode(errorCode.name())
                .documentation(documentation)
                .build();
    }

    // Validation error response
    public static ErrorResponseDto buildValidationErrorResponse(
            String path,
            Map<String, String> validationErrors) {

        String message = "Validation failed for " + validationErrors.size() + " field(s)";

        return ErrorResponseDto.builder()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .status(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(message)
                .path(path)
                .errorCode(ErrorCode.VALIDATION_ERROR.name())
                .documentation("https://api.example.com/docs/errors#validation")
                .validationErrors(validationErrors)
                .build();
    }

    public static ErrorResponseDto buildDuplicateErrorResponse(
            String path,
            String field,
            String message) {

        Map<String, String> validationErrors = Map.of(field, message);

        return ErrorResponseDto.builder()
                .statusCode(HttpStatus.CONFLICT.value())
                .status(HttpStatus.CONFLICT.getReasonPhrase())
                .message("Duplicate entry detected")
                .path(path)
                .errorCode(ErrorCode.DUPLICATE_ENTRY.name())
                .documentation("https://api.example.com/docs/errors#duplicate")
                .validationErrors(validationErrors)
                .build();
    }

    // Server error response
    public static ErrorResponseDto buildServerErrorResponse(
            String path,
            String message,
            boolean isDevelopment) {

        ErrorResponseDto.ErrorResponseDtoBuilder builder = ErrorResponseDto.builder()
                .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
                .message(isDevelopment ? message : "An unexpected error occurred")
                .path(path)
                .errorCode(ErrorCode.INTERNAL_SERVER_ERROR.name())
                .documentation("https://api.example.com/docs/errors#server-error");

        if (isDevelopment) {
            builder.debugMessage(message);
        }

        return builder.build();
    }
}
