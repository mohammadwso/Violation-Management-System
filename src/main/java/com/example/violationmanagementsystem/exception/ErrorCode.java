package com.example.violationmanagementsystem.exception;

public final class ErrorCode {


    public static final String NOT_FOUND = "NOT_FOUND";
    public static final String DATA_CONFLICT = "DATA_CONFLICT";
    public static final String BAD_REQUEST = "BAD_REQUEST";
    public static final String FORBIDDEN = "FORBIDDEN";
    public static final String EXTERNAL_SERVICE_ERROR = "EXTERNAL_SERVICE_ERROR";
    public static final String RESPONSE_STATUS_ERROR = "RESPONSE_STATUS_ERROR";

    public static final String VALIDATION_FAILED = "VALIDATION_FAILED";
    public static final String UNAUTHORIZED = "UNAUTHORIZED";

    // 404
    public static final String RESOURCE_NOT_FOUND = "RESOURCE_NOT_FOUND"; // Generic
    public static final String VIOLATION_NOT_FOUND = "VIOLATION_NOT_FOUND"; // Generic
    // 409


    // 5xx
    public static final String INTERNAL_SERVER_ERROR = "INTERNAL_SERVER_ERROR";
    public static final String REFERENCE_DATA_MISSING = "REFERENCE_DATA_MISSING"; // Generic
}
