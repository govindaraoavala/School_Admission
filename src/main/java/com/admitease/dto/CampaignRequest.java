package com.admitease.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CampaignRequest {
    @NotBlank(message = "Campaign name is required")
    private String name;

    @NotBlank(message = "Message template is required")
    private String messageTemplate;

    private String language = "en";

    private String targetPincodes;

    private String waTemplateName;
}
