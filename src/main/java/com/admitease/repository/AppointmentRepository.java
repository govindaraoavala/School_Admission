package com.admitease.repository;

import com.admitease.enums.AppointmentStatus;
import com.admitease.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
    List<Appointment> findBySchoolIdAndSlotDateOrderBySlotTimeAsc(UUID schoolId, LocalDate slotDate);
    
    @Query("SELECT a FROM Appointment a WHERE a.status = :status AND a.slotDate = :date")
    List<Appointment> findByStatusAndSlotDate(@Param("status") AppointmentStatus status, @Param("date") LocalDate date);
    
    @Query("SELECT a FROM Appointment a WHERE a.status = :status AND a.slotDate = :date AND a.slotTime >= :startTime AND a.slotTime <= :endTime")
    List<Appointment> findByStatusAndSlotDateAndSlotTimeBetween(
            @Param("status") AppointmentStatus status, 
            @Param("date") LocalDate date, 
            @Param("startTime") java.time.LocalTime startTime, 
            @Param("endTime") java.time.LocalTime endTime);
            
    int countBySchoolIdAndSlotDate(UUID schoolId, LocalDate slotDate);
}
