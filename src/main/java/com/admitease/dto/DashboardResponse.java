package com.admitease.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class DashboardResponse {
    private int totalLeads;
    private int interestedLeads;
    private int appointmentsToday;
    private int admissionsConfirmed;
    private BigDecimal totalRevenue;
    private List<LeadResponse> recentLeads;
}
