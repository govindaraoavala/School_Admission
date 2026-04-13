package com.admitease.dto;

import com.admitease.enums.LeadStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LeadStatusUpdateRequest {
    @NotNull(message = "Status is required")
    private LeadStatus status;
}
