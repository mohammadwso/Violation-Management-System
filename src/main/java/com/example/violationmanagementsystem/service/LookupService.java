package com.example.violationmanagementsystem.service;

import com.example.violationmanagementsystem.dto.response.ApiResponse;
import com.example.violationmanagementsystem.dto.response.LookupResponse;
import com.example.violationmanagementsystem.entity.Region;
import com.example.violationmanagementsystem.entity.ViolationType;
import com.example.violationmanagementsystem.enums.LookupEnums;
import com.example.violationmanagementsystem.exception.BadRequestException;
import com.example.violationmanagementsystem.mapper.LookupMapper;
import com.example.violationmanagementsystem.repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
public class LookupService {
    // TODO: DTOs
    private final RegionRepo regionRepo;

    private final SourceRepo sourceRepo;

    private final StatusRepo statusRepo;

    private final ViolationTypeRepo violationTypeRepo;

    private final RoleRepo roleRepo;
    private final LookupMapper lookupMapper;

    public List<Region> getRegions() {
        return regionRepo.findAll();
    }

    public List<ViolationType> getViolationTypes() {
        return violationTypeRepo.findAll();
    }

    public List<LookupResponse> getLookup(String lookupKey) {
        LookupEnums lookup = parseLookupKey(lookupKey);

        switch (lookup) {
            case REGION: return lookupMapper.map(this.regionRepo.findAll());
            case SOURCE: return lookupMapper.map(this.sourceRepo.findAll());
            case STATUS: return lookupMapper.map(this.statusRepo.findAll());
            case VIOLATION_TYPE: return lookupMapper.map(this.violationTypeRepo.findAll());
        }
        return new ArrayList<>();
    }

    private LookupEnums parseLookupKey(String lookupKey) {
        try {
            return LookupEnums.valueOf(lookupKey.toUpperCase());
        } catch (Exception e) {
            throw new BadRequestException(
                    String.format(
                            "Lookup Key: '%s' is not supported",
                            lookupKey
                    )
            );
        }
    }
}
