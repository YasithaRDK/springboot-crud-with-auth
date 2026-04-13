package com.edu.one.test.Application.utills;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.context.request.WebRequest;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class ExceptionUtils {

    private ExceptionUtils() {
        // Private constructor to prevent instantiation
    }

    // Check if running in development mode
    public static boolean isDevelopment(Environment environment) {
        return Arrays.stream(environment.getActiveProfiles()).anyMatch(profile -> profile.equals("dev")||
                profile.equals("test")||
                profile.equals("local"));
    }

    // Extract path from WebRequest
    public static String extractPath(WebRequest request) {
        String description = request.getDescription(false);
        log.debug("Request description: {}", description);

        if (description != null && description.startsWith("uri=")) {
            return description.substring(4);
        }

        return description != null ? description : "unknown";
    }

    // Extract validation errors
    public static Map<String, String> extractValidationErrors(
            org.springframework.validation.BindingResult bindingResult){

        Map<String, String> validationErrors = new HashMap<>();

        bindingResult.getAllErrors().forEach((error) -> {
            String fieldName = ((org.springframework.validation.FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            validationErrors.put(fieldName,errorMessage);
        });

        return validationErrors;
    }

    // Extract duplicate field from DataIntegrityViolationException
    public static DuplicateInfo extractDuplicateInfo(DataIntegrityViolationException ex) {
        String message = "Database constraint violation";
        String field = "unknown";

        if (ex.getMessage().contains("uk_student_email") || ex.getMessage().contains("email")) {
            message = "Student with this email already exists";
            field = "email";
        } else if (ex.getMessage().contains("uk_student_phone") || ex.getMessage().contains("phone")) {
            message = "Student with this phone number already exists";
            field = "phone";
        }

        return new DuplicateInfo(field, message);
    }

    // Helper class for duplicate info
    public static class DuplicateInfo {
        private final String field;
        private final String message;

        public DuplicateInfo(String field, String message) {
            this.field = field;
            this.message = message;
        }

        public String getField() { return field; }
        public String getMessage() { return message; }
    }
}
