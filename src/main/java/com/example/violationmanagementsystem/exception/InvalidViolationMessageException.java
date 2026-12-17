package com.example.violationmanagementsystem.exception;

import com.example.violationmanagementsystem.exception.base.AppException;
import org.springframework.http.HttpStatus;

public class InvalidViolationMessageException extends AppException {
    public InvalidViolationMessageException(String message) {
        super(message, ErrorCode.BAD_REQUEST, HttpStatus.BAD_REQUEST);
    }

    public InvalidViolationMessageException(String message, String errorCode) {
        super(message, errorCode, HttpStatus.BAD_REQUEST);
    }
}
