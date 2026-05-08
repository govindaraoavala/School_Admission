package com.admitease.service;

import com.admitease.dto.LeadResponse;
import com.admitease.enums.LeadSource;
import com.admitease.enums.LeadStatus;
import com.admitease.exception.ResourceNotFoundException;
import com.admitease.model.Lead;
import com.admitease.model.School;
import com.admitease.model.User;
import com.admitease.repository.LeadRepository;
import com.admitease.repository.SchoolRepository;
import com.admitease.repository.UserRepository;
import com.opencsv.CSVReader;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeadService {

    private final LeadRepository leadRepository;
    private final SchoolRepository schoolRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    public int uploadLeads(UUID schoolId, MultipartFile csvFile) {
        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new ResourceNotFoundException("School", "id", schoolId));

        List<Lead> leads = new ArrayList<>();
        
        try (CSVReader reader = new CSVReader(new InputStreamReader(csvFile.getInputStream()))) {
            String[] line;
            boolean isHeader = true;
            
            while ((line = reader.readNext()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                
                // Assuming CSV format: Parent Name, Phone, Area
                if (line.length >= 2) {
                    Lead lead = Lead.builder()
                            .school(school)
                            .parentName(line[0])
                            .phone(line[1])
                            .area(line.length > 2 ? line[2] : null)
                            .source(LeadSource.CSV_UPLOAD)
                            .status(LeadStatus.NEW)
                            .build();
                    leads.add(lead);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to process CSV file: " + e.getMessage());
        }

        List<Lead> savedLeads = leadRepository.saveAll(leads);
        return savedLeads.size();
    }

    public LeadResponse createLead(UUID schoolId, com.admitease.dto.LeadRequest request) {
        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new ResourceNotFoundException("School", "id", schoolId));

        Lead lead = Lead.builder()
                .school(school)
                .parentName(request.getParentName())
                .phone(request.getPhone())
                .childName(request.getChildName())
                .childAge(request.getChildAge())
                .area(request.getArea())
                .pincode(request.getPincode())
                .source(LeadSource.WALK_IN)
                .status(LeadStatus.NEW)
                .build();

        lead = leadRepository.save(lead);
        return mapToResponse(lead);
    }

    public List<LeadResponse> getLeads(UUID schoolId, LeadStatus status) {
        List<Lead> leads;
        if (status != null) {
            leads = leadRepository.findBySchoolIdAndStatus(schoolId, status);
        } else {
            leads = leadRepository.findBySchoolId(schoolId);
        }

        return leads.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public LeadResponse getLead(UUID id, UUID schoolId) {
        Lead lead = leadRepository.findByIdAndSchoolId(id, schoolId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead", "id", id));
        return mapToResponse(lead);
    }

    public LeadResponse updateLeadStatus(UUID id, UUID schoolId, LeadStatus status) {
        Lead lead = leadRepository.findByIdAndSchoolId(id, schoolId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead", "id", id));

        lead.setStatus(status);
        lead.setLastContacted(LocalDateTime.now());
        lead = leadRepository.save(lead);

        return mapToResponse(lead);
    }

    public LeadResponse assignLead(UUID leadId, UUID schoolId, UUID userId) {
        Lead lead = leadRepository.findByIdAndSchoolId(leadId, schoolId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead", "id", leadId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        lead.setAssignedTo(user);
        lead = leadRepository.save(lead);

        return mapToResponse(lead);
    }

    private LeadResponse mapToResponse(Lead lead) {
        LeadResponse response = modelMapper.map(lead, LeadResponse.class);
        response.setStatusLabel(lead.getStatus().name());
        if (lead.getAssignedTo() != null) {
            response.setAssignedToName(lead.getAssignedTo().getName());
        }
        return response;
    }
}
