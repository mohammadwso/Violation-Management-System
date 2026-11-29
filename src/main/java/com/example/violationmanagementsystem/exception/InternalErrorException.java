package com.example.violationmanagementsystem.exception;

import com.example.violationmanagementsystem.exception.base.AppException;
import org.springframework.http.HttpStatus;

public class InternalErrorException extends AppException {
    public InternalErrorException(String message) {
        super(message, ErrorCode.INTERNAL_SERVER_ERROR, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public InternalErrorException(String message, String errorCode) {
        super(message, errorCode, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
