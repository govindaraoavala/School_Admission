package com.admitease.controller;

import com.admitease.dto.CampaignRequest;
import com.admitease.dto.CampaignResponse;
import com.admitease.service.CampaignService;
import com.admitease.util.ApiResponse;
import com.admitease.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/campaigns")
@RequiredArgsConstructor
public class CampaignController {

    private final CampaignService campaignService;

    @PostMapping
    public ResponseEntity<ApiResponse<CampaignResponse>> createCampaign(
            @RequestParam("schoolId") UUID schoolId,
            @Valid @RequestBody CampaignRequest request,
            Authentication auth) {

        UUID validatedSchoolId = SecurityUtils.resolveSchoolId(auth, schoolId);
        CampaignResponse result = campaignService.createCampaign(validatedSchoolId, request);
        return ResponseEntity.ok(ApiResponse.success(result, "Campaign created successfully"));
    }

    @PostMapping("/{id}/launch")
    public ResponseEntity<ApiResponse<CampaignResponse>> launchCampaign(@PathVariable UUID id) {
        CampaignResponse result = campaignService.launchCampaign(id);
        return ResponseEntity.ok(ApiResponse.success(result, "Campaign launched successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CampaignResponse>>> getCampaigns(
            @RequestParam("schoolId") UUID schoolId,
            Authentication auth) {

        UUID validatedSchoolId = SecurityUtils.resolveSchoolId(auth, schoolId);
        List<CampaignResponse> result = campaignService.getCampaigns(validatedSchoolId);
        return ResponseEntity.ok(ApiResponse.success(result, "Campaigns fetched successfully"));
    }

    @GetMapping("/{id}/stats")
    public ResponseEntity<ApiResponse<CampaignResponse>> getCampaignStats(@PathVariable UUID id) {
        CampaignResponse result = campaignService.getCampaignStats(id);
        return ResponseEntity.ok(ApiResponse.success(result, "Campaign stats fetched successfully"));
    }
}
