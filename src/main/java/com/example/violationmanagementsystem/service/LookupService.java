package com.example.violationmanagementsystem.service;

import com.example.violationmanagementsystem.entity.Region;
import com.example.violationmanagementsystem.entity.Source;
import com.example.violationmanagementsystem.entity.ViolationType;
import com.example.violationmanagementsystem.repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@RequiredArgsConstructor
@Service
public class LookupService {
    // TODO: DTOs
    private final RegionRepo regionRepo;

    private final SourceRepo sourceRepo;

    private final ViolationTypeRepo violationTypeRepo;

    private final RoleRepo roleRepo;

    public List<Region> getRegions() {
        return regionRepo.findAll();
    }

    public List<ViolationType> getViolationTypes() {
        return violationTypeRepo.findAll();
    }
}
