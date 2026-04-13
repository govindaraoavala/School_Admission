package com.admitease.controller;

import com.admitease.dto.LeadResponse;
import com.admitease.dto.LeadStatusUpdateRequest;
import com.admitease.enums.LeadStatus;
import com.admitease.service.LeadService;
import com.admitease.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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
            @RequestParam("file") MultipartFile file) {
            
        int count = leadService.uploadLeads(schoolId, file);
        return ResponseEntity.ok(ApiResponse.success(count, "Successfully uploaded " + count + " leads"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<LeadResponse>>> getLeads(
            @RequestParam("schoolId") UUID schoolId,
            @RequestParam(value = "status", required = false) LeadStatus status) {
            
        List<LeadResponse> leads = leadService.getLeads(schoolId, status);
        return ResponseEntity.ok(ApiResponse.success(leads, "Leads fetched successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LeadResponse>> getLead(@PathVariable UUID id) {
        LeadResponse result = leadService.getLead(id);
        return ResponseEntity.ok(ApiResponse.success(result, "Lead fetched successfully"));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<LeadResponse>> updateLeadStatus(
            @PathVariable UUID id,
            @Valid @RequestBody LeadStatusUpdateRequest request) {
            
        LeadResponse result = leadService.updateLeadStatus(id, request.getStatus());
        return ResponseEntity.ok(ApiResponse.success(result, "Status updated successfully"));
    }

    @PostMapping("/{id}/assign")
    public ResponseEntity<ApiResponse<LeadResponse>> assignLead(
            @PathVariable UUID id,
            @RequestParam("userId") UUID userId) {
            
        LeadResponse result = leadService.assignLead(id, userId);
        return ResponseEntity.ok(ApiResponse.success(result, "Lead assigned successfully"));
    }
}
