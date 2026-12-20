package com.example.violationmanagementsystem.factory;

import com.example.violationmanagementsystem.dto.internal.ViolationDraft;
import com.example.violationmanagementsystem.dto.message.VimViolationMessage;

import com.example.violationmanagementsystem.entity.VimViolation;

import com.example.violationmanagementsystem.enums.SourceCode;
import com.example.violationmanagementsystem.exception.InvalidViolationMessageException;
import com.example.violationmanagementsystem.repo.VimViolationRepo;
import com.example.violationmanagementsystem.utils.VehicleIdUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Date;

@Slf4j
@RequiredArgsConstructor
@Component
public class VimViolationFactory implements ViolationFactory<VimViolationMessage, VimViolation> {

    private final VimViolationRepo vimViolationRepo;

    @Override
    public SourceCode source() {
        return SourceCode.VIM;
    }

    @Override
    public ViolationDraft toDraft(VimViolationMessage violationMessage) {
        try {

            return ViolationDraft.builder()
                    .latitude(violationMessage.latitude())
                    .longitude(violationMessage.longitude())
                    .plateNumber(violationMessage.plateNumber())
                    .violatorId(violationMessage.violatorId())
                    .violationDate(Date.from(Instant.parse(violationMessage.violationDate())))
                    .regionCode(VehicleIdUtils.extractRegionCode(violationMessage.vehicleId()))
                    .violationTypeCode(violationMessage.violationType())
                    .source(source())
                    .stagedImageKey(violationMessage.imageKey())
                    .build();

        } catch (IllegalArgumentException | DateTimeParseException e) {
            log.error(String.valueOf(e));
            throw new InvalidViolationMessageException("invalid message: " + e.getMessage());
        }
    }

    @Override
    public VimViolation newEntity(VimViolationMessage violationMessage) {
        VimViolation vIm = new VimViolation();
        vIm.setVehicleId(violationMessage.vehicleId());
        vIm.setEventId(violationMessage.eventId());
        return vIm;
    }

    @Override
    public boolean alreadyIngested(VimViolationMessage violationMessage) {
        return vimViolationRepo.existsByEventId(violationMessage.eventId());
    }

}