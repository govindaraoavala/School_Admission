package com.admitease.dto;

import com.admitease.enums.AppointmentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Data
@Builder
public class AppointmentResponse {
    private UUID id;
    private UUID leadId;
    private String leadParentName;
    private String leadPhone;
    private UUID schoolId;
    private LocalDate slotDate;
    private LocalTime slotTime;
    private AppointmentStatus status;
    private String notes;
    private LocalDateTime createdAt;
}
