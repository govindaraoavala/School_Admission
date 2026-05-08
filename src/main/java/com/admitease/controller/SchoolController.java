package com.admitease.controller;

import com.admitease.dto.DashboardResponse;
import com.admitease.dto.SchoolRequest;
import com.admitease.dto.SchoolResponse;
import com.admitease.service.SchoolService;
import com.admitease.util.ApiResponse;
import com.admitease.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/schools")
@RequiredArgsConstructor
public class SchoolController {

    private final SchoolService schoolService;

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<SchoolResponse>> createSchool(@Valid @RequestBody SchoolRequest request) {
        SchoolResponse response = schoolService.createSchool(request);
        return ResponseEntity.ok(ApiResponse.success(response, "School created successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SchoolResponse>> getSchool(
            @PathVariable UUID id,
            Authentication auth) {

        SecurityUtils.resolveSchoolId(auth, id);
        SchoolResponse response = schoolService.getSchool(id);
        return ResponseEntity.ok(ApiResponse.success(response, "School fetched successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SCHOOL_ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<SchoolResponse>> updateSchool(
            @PathVariable UUID id,
            @Valid @RequestBody SchoolRequest request,
            Authentication auth) {

        SecurityUtils.resolveSchoolId(auth, id);
        SchoolResponse response = schoolService.updateSchool(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "School updated successfully"));
    }

    @GetMapping("/{id}/dashboard")
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboardStats(
            @PathVariable UUID id,
            Authentication auth) {

        SecurityUtils.resolveSchoolId(auth, id);
        DashboardResponse response = schoolService.getDashboardStats(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Dashboard stats fetched successfully"));
    }
}
