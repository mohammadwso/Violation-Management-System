package com.example.violationmanagementsystem.utils;

import com.example.violationmanagementsystem.exception.InvalidViolationMessageException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;


@RequiredArgsConstructor
@Component
public class MessageValidator {
    private final Validator validator;

    public <T> void validate(T message) {
        Set<ConstraintViolation<T>> violations = validator.validate(message);
        if (!violations.isEmpty()) {
            String details = violations.stream()
                    .map(v -> v.getPropertyPath() + " " + v.getMessage())
                    .sorted()
                    .collect(Collectors.joining(", "));
            throw new InvalidViolationMessageException("Invalid message: " + details);
        }
    }

}
