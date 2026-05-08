package com.admitease.controller;

import com.admitease.dto.LeadResponse;
import com.admitease.dto.LeadRequest;
import com.admitease.dto.LeadStatusUpdateRequest;
import com.admitease.enums.LeadStatus;
import com.admitease.service.LeadService;
import com.admitease.util.ApiResponse;
import com.admitease.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/leads")
@RequiredArgsConstructor
public class LeadController {

    private final LeadService leadService;

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<Integer>> uploadLeads(
            @RequestParam("schoolId") UUID schoolId,
            @RequestParam("file") MultipartFile file,
            Authentication auth) {

        UUID validatedSchoolId = SecurityUtils.resolveSchoolId(auth, schoolId);
        int count = leadService.uploadLeads(validatedSchoolId, file);
        return ResponseEntity.ok(ApiResponse.success(count, "Successfully uploaded " + count + " leads"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<LeadResponse>> createLead(
            @RequestParam("schoolId") UUID schoolId,
            @Valid @RequestBody LeadRequest request,
            Authentication auth) {

        UUID validatedSchoolId = SecurityUtils.resolveSchoolId(auth, schoolId);
        LeadResponse result = leadService.createLead(validatedSchoolId, request);
        return ResponseEntity.ok(ApiResponse.success(result, "Lead created successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<LeadResponse>>> getLeads(
            @RequestParam("schoolId") UUID schoolId,
            @RequestParam(value = "status", required = false) LeadStatus status,
            Authentication auth) {

        UUID validatedSchoolId = SecurityUtils.resolveSchoolId(auth, schoolId);
        List<LeadResponse> leads = leadService.getLeads(validatedSchoolId, status);
        return ResponseEntity.ok(ApiResponse.success(leads, "Leads fetched successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LeadResponse>> getLead(
            @PathVariable UUID id,
            @RequestParam(value = "schoolId", required = false) UUID schoolId,
            Authentication auth) {
        UUID resolvedSchoolId = SecurityUtils.resolveSchoolId(auth, schoolId);
        LeadResponse result = leadService.getLead(id, resolvedSchoolId);
        return ResponseEntity.ok(ApiResponse.success(result, "Lead fetched successfully"));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<LeadResponse>> updateLeadStatus(
            @PathVariable UUID id,
            @Valid @RequestBody LeadStatusUpdateRequest request,
            Authentication auth) {
        UUID schoolId = SecurityUtils.resolveSchoolId(auth, null);
        LeadResponse result = leadService.updateLeadStatus(id, schoolId, request.getStatus());
        return ResponseEntity.ok(ApiResponse.success(result, "Status updated successfully"));
    }

    @PostMapping("/{id}/assign")
    public ResponseEntity<ApiResponse<LeadResponse>> assignLead(
            @PathVariable UUID id,
            @RequestParam("userId") UUID userId,
            Authentication auth) {
        UUID schoolId = SecurityUtils.resolveSchoolId(auth, null);
        LeadResponse result = leadService.assignLead(id, schoolId, userId);
        return ResponseEntity.ok(ApiResponse.success(result, "Lead assigned successfully"));
    }
}
