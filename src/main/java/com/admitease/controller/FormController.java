package com.admitease.controller;

import com.admitease.dto.FormRequest;
import com.admitease.model.AdmissionForm;
import com.admitease.service.FormService;
import com.admitease.util.ApiResponse;
import com.admitease.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/forms")
@RequiredArgsConstructor
public class FormController {

    private final FormService formService;

    @GetMapping("/{token}/public")
    public ResponseEntity<ApiResponse<AdmissionForm>> getPublicForm(@PathVariable String token) {
        AdmissionForm form = formService.getPublicForm(token);
        return ResponseEntity.ok(ApiResponse.success(form, "Form fetched successfully"));
    }

    @PutMapping("/{token}/step/{step}")
    public ResponseEntity<ApiResponse<AdmissionForm>> saveFormStep(
            @PathVariable String token,
            @PathVariable int step,
            @RequestBody FormRequest request) {
            
        AdmissionForm form = formService.saveFormStep(token, request, step);
        return ResponseEntity.ok(ApiResponse.success(form, "Step " + step + " saved successfully"));
    }

    @PostMapping("/{token}/submit")
    public ResponseEntity<ApiResponse<AdmissionForm>> submitForm(@PathVariable String token) {
        AdmissionForm form = formService.submitForm(token);
        return ResponseEntity.ok(ApiResponse.success(form, "Form submitted successfully"));
    }

    @PostMapping("/{token}/documents")
    public ResponseEntity<ApiResponse<AdmissionForm>> uploadDocument(
            @PathVariable String token,
            @RequestParam("file") MultipartFile file,
            @RequestParam("documentType") String documentType) {
            
        AdmissionForm form = formService.uploadDocument(token, file, documentType);
        return ResponseEntity.ok(ApiResponse.success(form, "Document uploaded successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AdmissionForm>>> getForms(
            @RequestParam("schoolId") UUID schoolId,
            Authentication auth) {

        UUID validatedSchoolId = SecurityUtils.resolveSchoolId(auth, schoolId);
        List<AdmissionForm> forms = formService.getForms(validatedSchoolId);
        return ResponseEntity.ok(ApiResponse.success(forms, "Forms fetched successfully"));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('SCHOOL_ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> approveForm(
            @PathVariable UUID id,
            @RequestParam("reviewerId") UUID reviewerId) {
            
        formService.approveForm(id, reviewerId);
        return ResponseEntity.ok(ApiResponse.success("Form approved successfully"));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('SCHOOL_ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> rejectForm(
            @PathVariable UUID id,
            @RequestParam("reason") String reason,
            @RequestParam("reviewerId") UUID reviewerId) {
            
        formService.rejectForm(id, reason, reviewerId);
        return ResponseEntity.ok(ApiResponse.success("Form rejected successfully"));
    }
}
