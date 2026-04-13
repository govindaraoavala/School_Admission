package com.admitease.service;

import com.admitease.dto.AppointmentRequest;
import com.admitease.enums.AppointmentStatus;
import com.admitease.enums.LeadStatus;
import com.admitease.exception.ResourceNotFoundException;
import com.admitease.model.AdmissionForm;
import com.admitease.model.Appointment;
import com.admitease.model.Lead;
import com.admitease.model.School;
import com.admitease.repository.AdmissionFormRepository;
import com.admitease.repository.AppointmentRepository;
import com.admitease.repository.LeadRepository;
import com.admitease.repository.SchoolRepository;
import com.admitease.util.MessageTemplates;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final LeadRepository leadRepository;
    private final SchoolRepository schoolRepository;
    private final AdmissionFormRepository formRepository;
    private final WhatsAppService whatsAppService;
    private final ModelMapper modelMapper;

    public List<LocalTime> getAvailableSlots(UUID schoolId, LocalDate date) {
        List<LocalTime> defaultSlots = List.of(
            LocalTime.of(9, 0),
            LocalTime.of(10, 0),
            LocalTime.of(11, 0),
            LocalTime.of(14, 0),
            LocalTime.of(15, 0),
            LocalTime.of(16, 0)
        );

        List<Appointment> existingBookings = appointmentRepository.findBySchoolIdAndSlotDateOrderBySlotTimeAsc(schoolId, date);
        
        List<LocalTime> availableSlots = new ArrayList<>();
        for (LocalTime slot : defaultSlots) {
            long bookingsForSlot = existingBookings.stream()
                .filter(a -> a.getSlotTime().equals(slot) && a.getStatus() != AppointmentStatus.CANCELLED)
                .count();
                
            if (bookingsForSlot < 3) {
                availableSlots.add(slot);
            }
        }
        
        return availableSlots;
    }

    public Appointment bookAppointment(AppointmentRequest request) {
        School school = schoolRepository.findById(request.getSchoolId())
                .orElseThrow(() -> new ResourceNotFoundException("School", "id", request.getSchoolId()));
                
        Lead lead = leadRepository.findById(request.getLeadId())
                .orElseThrow(() -> new ResourceNotFoundException("Lead", "id", request.getLeadId()));
                
        AdmissionForm form = null;
        if (request.getFormId() != null) {
            form = formRepository.findById(request.getFormId())
                .orElse(null);
        }

        Appointment appt = Appointment.builder()
                .school(school)
                .lead(lead)
                .form(form)
                .slotDate(request.getSlotDate())
                .slotTime(request.getSlotTime())
                .notes(request.getNotes())
                .status(AppointmentStatus.BOOKED)
                .reminder24hSent(false)
                .reminder2hSent(false)
                .build();
                
        appt = appointmentRepository.save(appt);
        
        lead.setStatus(LeadStatus.APPOINTED);
        leadRepository.save(lead);
        
        String message = MessageTemplates.APPOINTMENT_CONFIRMATION
                .replace("{schoolName}", school.getName())
                .replace("{date}", request.getSlotDate().toString())
                .replace("{time}", request.getSlotTime().toString());
                
        whatsAppService.sendTextMessage(lead.getPhone(), message);
        
        return appt;
    }

    public List<Appointment> getTodaysAppointments(UUID schoolId) {
        return appointmentRepository.findBySchoolIdAndSlotDateOrderBySlotTimeAsc(schoolId, LocalDate.now());
    }

    public Appointment updateStatus(UUID id, AppointmentStatus status) {
        Appointment appt = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", id));
                
        appt.setStatus(status);
        return appointmentRepository.save(appt);
    }
}
