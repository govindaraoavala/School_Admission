package com.admitease.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Data
public class AppointmentRequest {
    @NotNull(message = "School ID is required")
    private UUID schoolId;

    @NotNull(message = "Lead ID is required")
    private UUID leadId;

    private UUID formId;

    @NotNull(message = "Slot date is required")
    private LocalDate slotDate;

    @NotNull(message = "Slot time is required")
    private LocalTime slotTime;

    private String notes;
}
