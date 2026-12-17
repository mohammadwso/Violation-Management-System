package com.example.violationmanagementsystem.dto.internal;

import com.example.violationmanagementsystem.enums.SourceCode;
import lombok.Builder;

import java.util.Date;

@Builder
public record ViolationDraft(
        Double latitude,
        Double longitude,
        String plateNumber,
        String violatorId,
        Date violationDate,
        String regionCode,
        String violationTypeCode,
        SourceCode source,
        String stagedImageKey
) {
}