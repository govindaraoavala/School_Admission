package com.admitease.controller;

import com.admitease.dto.AppointmentRequest;
import com.admitease.enums.AppointmentStatus;
import com.admitease.model.Appointment;
import com.admitease.service.AppointmentService;
import com.admitease.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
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

    @GetMapping("/slots")
    public ResponseEntity<ApiResponse<List<LocalTime>>> getAvailableSlots(
            @RequestParam("schoolId") UUID schoolId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
            
        List<LocalTime> slots = appointmentService.getAvailableSlots(schoolId, date);
        return ResponseEntity.ok(ApiResponse.success(slots, "Available slots fetched"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Appointment>> bookAppointment(@Valid @RequestBody AppointmentRequest request) {
        Appointment appt = appointmentService.bookAppointment(request);
        return ResponseEntity.ok(ApiResponse.success(appt, "Appointment booked successfully"));
    }

    @GetMapping("/today")
    public ResponseEntity<ApiResponse<List<Appointment>>> getTodaysAppointments(@RequestParam("schoolId") UUID schoolId) {
        List<Appointment> apps = appointmentService.getTodaysAppointments(schoolId);
        return ResponseEntity.ok(ApiResponse.success(apps, "Today's appointments fetched"));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Appointment>> updateStatus(
            @PathVariable UUID id,
            @RequestParam("status") AppointmentStatus status) {
            
        Appointment appt = appointmentService.updateStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success(appt, "Appointment status updated"));
    }
}
