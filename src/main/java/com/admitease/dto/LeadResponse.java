package com.admitease.dto;

import com.admitease.enums.LeadSource;
import com.admitease.enums.LeadStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class LeadResponse {
    private UUID id;
    private String parentName;
    private String phone;
    private String alternatePhone;
    private String area;
    private String pincode;

    private String childName;
    private LocalDate childDob;
    private Integer childAge;
    private String classApplying;
    private String currentSchool;

    private LeadStatus status;
    private String statusLabel; // E.g., user-friendly string for the UI

    private String assignedToName;
    private LocalDateTime lastContacted;
    private String notes;
    private LeadSource source;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
