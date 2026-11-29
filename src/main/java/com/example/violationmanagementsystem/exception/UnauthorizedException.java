package com.example.violationmanagementsystem.exception;

import com.example.violationmanagementsystem.exception.base.AppException;
import org.springframework.http.HttpStatus;

public class UnauthorizedException extends AppException {
    public UnauthorizedException(String message) {
        super(message,ErrorCode.UNAUTHORIZED, HttpStatus.UNAUTHORIZED);
    }
}
