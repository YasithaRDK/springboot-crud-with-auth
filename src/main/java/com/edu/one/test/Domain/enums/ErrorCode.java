package com.edu.one.test.Domain.enums;

import lombok.Getter;

@Getter
public enum ErrorCode {
    RESOURCE_NOT_FOUND,
    VALIDATION_ERROR,
    INTERNAL_SERVER_ERROR,
    DUPLICATE_ENTRY,
    BAD_REQUEST,
    UNAUTHORIZED,
    FORBIDDEN,
    ACCESS_DENIED,
}
