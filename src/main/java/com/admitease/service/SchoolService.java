package com.admitease.service;

import com.admitease.dto.DashboardResponse;
import com.admitease.dto.LeadResponse;
import com.admitease.dto.SchoolRequest;
import com.admitease.dto.SchoolResponse;
import com.admitease.enums.LeadStatus;
import com.admitease.enums.PaymentStatus;
import com.admitease.exception.ResourceNotFoundException;
import com.admitease.model.School;
import com.admitease.repository.AppointmentRepository;
import com.admitease.repository.LeadRepository;
import com.admitease.repository.PaymentRepository;
import com.admitease.repository.SchoolRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SchoolService {

    private final SchoolRepository schoolRepository;
    private final LeadRepository leadRepository;
    private final AppointmentRepository appointmentRepository;
    private final PaymentRepository paymentRepository;
    private final ModelMapper modelMapper;

    public SchoolResponse createSchool(SchoolRequest request) {
        School school = modelMapper.map(request, School.class);
        school = schoolRepository.save(school);
        return modelMapper.map(school, SchoolResponse.class);
    }

    public SchoolResponse getSchool(UUID id) {
        School school = schoolRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("School", "id", id));
        return modelMapper.map(school, SchoolResponse.class);
    }

    public SchoolResponse updateSchool(UUID id, SchoolRequest request) {
        School school = schoolRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("School", "id", id));
                
        modelMapper.map(request, school);
        school = schoolRepository.save(school);
        return modelMapper.map(school, SchoolResponse.class);
    }

    public DashboardResponse getDashboardStats(UUID schoolId) {
        // Validate school exists
        schoolRepository.findById(schoolId)
                .orElseThrow(() -> new ResourceNotFoundException("School", "id", schoolId));

        int totalLeads = leadRepository.countBySchoolId(schoolId);
        int interestedLeads = leadRepository.countBySchoolIdAndStatus(schoolId, LeadStatus.INTERESTED);
        int appointmentsToday = appointmentRepository.countBySchoolIdAndSlotDate(schoolId, LocalDate.now());
        int admissionsConfirmed = leadRepository.countBySchoolIdAndStatus(schoolId, LeadStatus.ADMITTED);
        
        BigDecimal totalRevenue = paymentRepository.sumAmountBySchoolIdAndStatus(schoolId, PaymentStatus.PAID);
        
        List<LeadResponse> recentLeads = leadRepository.findBySchoolId(schoolId).stream()
                .sorted((l1, l2) -> l2.getCreatedAt().compareTo(l1.getCreatedAt()))
                .limit(10)
                .map(l -> {
                    LeadResponse resp = modelMapper.map(l, LeadResponse.class);
                    resp.setStatusLabel(l.getStatus().name());
                    if (l.getAssignedTo() != null) {
                        resp.setAssignedToName(l.getAssignedTo().getName());
                    }
                    return resp;
                })
                .collect(Collectors.toList());

        return DashboardResponse.builder()
                .totalLeads(totalLeads)
                .interestedLeads(interestedLeads)
                .appointmentsToday(appointmentsToday)
                .admissionsConfirmed(admissionsConfirmed)
                .totalRevenue(totalRevenue)
                .recentLeads(recentLeads)
                .build();
    }
}
