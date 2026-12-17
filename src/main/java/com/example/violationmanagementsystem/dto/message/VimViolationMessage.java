package com.example.violationmanagementsystem.dto.message;

import jakarta.validation.constraints.*;

// kafka
public record VimViolationMessage(
        @NotBlank String eventId,
        @NotBlank @Pattern(regexp = "VIM", message = "must be VIM") String source,
        @NotBlank String plateNumber,
        @NotBlank String violationType,
        @NotNull @DecimalMin("-90") @DecimalMax("90") Double latitude,
        @NotNull @DecimalMin("-180") @DecimalMax("180") Double longitude,
        @NotBlank String violationDate,
        @NotBlank @Pattern(
                regexp = "^[A-Z]{2}-\\d{2}-[A-Z]+-\\d+$",
                message = "must look like SA-04-VIM-0035"
        )
        String vehicleId,
        @NotBlank String violatorId,
        @NotBlank String imageKey
) implements ViolationMessage {
}
