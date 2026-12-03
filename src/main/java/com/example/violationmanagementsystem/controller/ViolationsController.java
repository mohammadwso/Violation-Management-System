package com.example.violationmanagementsystem.controller;

import com.example.violationmanagementsystem.dto.request.CreateViolationRequest;
import com.example.violationmanagementsystem.dto.request.DecideViolationRequest;
import com.example.violationmanagementsystem.dto.request.ViolationImageRequest;
import com.example.violationmanagementsystem.dto.response.ApiResponse;
import com.example.violationmanagementsystem.exception.BadRequestException;
import com.example.violationmanagementsystem.security.AppUserDetails;
import com.example.violationmanagementsystem.security.Roles;
import com.example.violationmanagementsystem.service.ViolationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/violations")
public class ViolationsController {

    @Autowired
    ViolationService violationService;

    @PostMapping("/images")
    @PreAuthorize("hasRole('" + Roles.INSPECTOR + "')")
    public ResponseEntity<?> uploadViolationImage(
            @Valid @ModelAttribute ViolationImageRequest request,
            @AuthenticationPrincipal AppUserDetails userDetails
    ) throws IOException {
        return ApiResponse.successDataAndStatus(violationService.storeImage(request.image(), userDetails), HttpStatus.CREATED);
    }

    @PostMapping("")
    @PreAuthorize("hasRole('" + Roles.INSPECTOR + "')")
    public ResponseEntity<?> createViolation(
            @Valid @RequestBody CreateViolationRequest request,
            @AuthenticationPrincipal AppUserDetails userDetails
    ) throws BadRequestException {
        return
                ApiResponse.successDataAndStatus(violationService.createViolation(request, userDetails), HttpStatus.CREATED);
    }

    @GetMapping("")
    public ResponseEntity<?> getViolations(@AuthenticationPrincipal AppUserDetails userDetails) {
        return ApiResponse.successData(violationService.getViolations(userDetails));

    }

    @PostMapping("/claim")
    @PreAuthorize("hasRole('" + Roles.OPERATOR + "')")
    public ResponseEntity<?> claimViolations(
            @AuthenticationPrincipal AppUserDetails userDetails) {
        return ApiResponse.successData(violationService.claimViolations(userDetails));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getViolation(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @PathVariable Long id) {
        return ApiResponse.successData(violationService.getViolation(userDetails, id));
    }

    @PostMapping("/{id}/accept")
    @PreAuthorize("hasRole('" + Roles.OPERATOR + "')")
    public ResponseEntity<?> acceptViolation(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @PathVariable Long id) {
            return ApiResponse.successData(violationService.decideViolation(id, userDetails, true, null));

    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('" + Roles.OPERATOR + "')")
    public ResponseEntity<?> rejectViolation(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @RequestBody(required = false) DecideViolationRequest request,
            @PathVariable Long id) {
        return ApiResponse.successData(violationService.decideViolation(id, userDetails, false, request));
    }
}
