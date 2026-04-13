package com.admitease.scheduler;

import com.admitease.enums.AppointmentStatus;
import com.admitease.model.Appointment;
import com.admitease.repository.AppointmentRepository;
import com.admitease.service.WhatsAppService;
import com.admitease.util.MessageTemplates;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AppointmentReminderScheduler {

    private final AppointmentRepository appointmentRepository;
    private final WhatsAppService whatsAppService;

    // Run every hour
    @Scheduled(cron = "0 0 * * * *")
    public void send24HourReminders() {
        log.info("Running 24-hour appointment reminder job");
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        
        List<Appointment> upcoming = appointmentRepository.findByStatusAndSlotDate(AppointmentStatus.BOOKED, tomorrow);
        
        for (Appointment appt : upcoming) {
            if (!appt.getReminder24hSent()) {
                String msg = MessageTemplates.APPOINTMENT_REMINDER_24H
                        .replace("{schoolName}", appt.getSchool().getName())
                        .replace("{date}", appt.getSlotDate().toString())
                        .replace("{time}", appt.getSlotTime().toString());
                        
                whatsAppService.sendTextMessage(appt.getLead().getPhone(), msg);
                
                appt.setReminder24hSent(true);
                appointmentRepository.save(appt);
            }
        }
    }

    // Run every 15 minutes
    @Scheduled(cron = "0 0/15 * * * *")
    public void send2HourReminders() {
        log.info("Running 2-hour appointment reminder job");
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        LocalTime windowStart = now.plusMinutes(105); // 1h 45m
        LocalTime windowEnd = now.plusMinutes(135);   // 2h 15m
        
        List<Appointment> soon = appointmentRepository.findByStatusAndSlotDateAndSlotTimeBetween(
                AppointmentStatus.BOOKED, today, windowStart, windowEnd);
                
        for (Appointment appt : soon) {
            if (!appt.getReminder2hSent()) {
                String msg = MessageTemplates.APPOINTMENT_REMINDER_2H
                        .replace("{schoolName}", appt.getSchool().getName())
                        .replace("{time}", appt.getSlotTime().toString());
                        
                whatsAppService.sendTextMessage(appt.getLead().getPhone(), msg);
                
                appt.setReminder2hSent(true);
                appointmentRepository.save(appt);
            }
        }
    }
}
