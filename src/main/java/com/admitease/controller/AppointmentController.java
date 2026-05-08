package com.admitease.controller;

import com.admitease.dto.AppointmentRequest;
import com.admitease.dto.AppointmentResponse;
import com.admitease.enums.AppointmentStatus;
import com.admitease.model.Appointment;
import com.admitease.service.AppointmentService;
import com.admitease.util.ApiResponse;
import com.admitease.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    private AppointmentResponse mapToResponse(Appointment appt) {
        return AppointmentResponse.builder()
                .id(appt.getId())
                .leadId(appt.getLead().getId())
                .leadParentName(appt.getLead().getParentName())
                .leadPhone(appt.getLead().getPhone())
                .schoolId(appt.getSchool().getId())
                .slotDate(appt.getSlotDate())
                .slotTime(appt.getSlotTime())
                .status(appt.getStatus())
                .notes(appt.getNotes())
                .createdAt(appt.getCreatedAt())
                .build();
    }

    @GetMapping("/slots")
    public ResponseEntity<ApiResponse<List<LocalTime>>> getAvailableSlots(
            @RequestParam("schoolId") UUID schoolId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
            
        List<LocalTime> slots = appointmentService.getAvailableSlots(schoolId, date);
        return ResponseEntity.ok(ApiResponse.success(slots, "Available slots fetched"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AppointmentResponse>> bookAppointment(@Valid @RequestBody AppointmentRequest request) {
        Appointment appt = appointmentService.bookAppointment(request);
        return ResponseEntity.ok(ApiResponse.success(mapToResponse(appt), "Appointment booked successfully"));
    }

    @GetMapping("/today")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getTodaysAppointments(
            @RequestParam("schoolId") UUID schoolId,
            Authentication auth) {

        UUID validatedSchoolId = SecurityUtils.resolveSchoolId(auth, schoolId);
        List<Appointment> apps = appointmentService.getTodaysAppointments(validatedSchoolId);
        List<AppointmentResponse> responses = apps.stream().map(this::mapToResponse).toList();
        return ResponseEntity.ok(ApiResponse.success(responses, "Today's appointments fetched"));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<AppointmentResponse>> updateStatus(
            @PathVariable UUID id,
            @RequestParam("status") AppointmentStatus status) {
            
        Appointment appt = appointmentService.updateStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success(mapToResponse(appt), "Appointment status updated"));
    }
}
