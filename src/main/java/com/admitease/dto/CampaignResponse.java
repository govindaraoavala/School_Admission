package com.admitease.dto;

import com.admitease.enums.CampaignStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class CampaignResponse {
    private UUID id;
    private String name;
    private String messageTemplate;
    private String language;
    private String targetPincodes;
    private String waTemplateName;
    private CampaignStatus status;

    private Integer totalLeads;
    private Integer totalSent;
    private Integer totalDelivered;
    private Integer totalRead;
    private Integer totalResponded;
    private Integer totalConverted;

    private Double conversionRate; // newly added calculated field

    private LocalDateTime scheduledAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
}
