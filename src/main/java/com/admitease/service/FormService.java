package com.admitease.service;

import com.admitease.dto.FormRequest;
import com.admitease.enums.FormStatus;
import com.admitease.enums.LeadStatus;
import com.admitease.exception.ResourceNotFoundException;
import com.admitease.model.AdmissionForm;
import com.admitease.model.Lead;
import com.admitease.model.School;
import com.admitease.model.User;
import com.admitease.repository.AdmissionFormRepository;
import com.admitease.repository.LeadRepository;
import com.admitease.repository.SchoolRepository;
import com.admitease.repository.UserRepository;
import com.admitease.util.FileUtil;
import com.admitease.util.MessageTemplates;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FormService {

    private final AdmissionFormRepository formRepository;
    private final LeadRepository leadRepository;
    private final SchoolRepository schoolRepository;
    private final UserRepository userRepository;
    private final WhatsAppService whatsAppService;
    private final S3Service s3Service;
    private final ModelMapper modelMapper;

    public void createFormToken(UUID leadId, UUID schoolId) {
        Lead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead", "id", leadId));
        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new ResourceNotFoundException("School", "id", schoolId));

        String token = UUID.randomUUID().toString();
        
        AdmissionForm form = AdmissionForm.builder()
                .lead(lead)
                .school(school)
                .formToken(token)
                .status(FormStatus.DRAFT)
                .currentStep(1)
                .nationality("Indian")
                .studentName(lead.getChildName())
                .fatherName(lead.getParentName())
                .fatherPhone(lead.getPhone())
                .classApplying(lead.getClassApplying())
                .build();
                
        formRepository.save(form);
        
        lead.setStatus(LeadStatus.FORM_SENT);
        leadRepository.save(lead);
        
        String formLink = "https://admitease.in/form/" + token;
        
        String message = MessageTemplates.FORM_REMINDER
                .replace("{parentName}", lead.getParentName())
                .replace("{schoolName}", school.getName())
                .replace("{formLink}", formLink);
                
        whatsAppService.sendTextMessage(lead.getPhone(), message);
    }

    public AdmissionForm getPublicForm(String token) {
        return formRepository.findByFormToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("AdmissionForm", "token", token));
    }

    public AdmissionForm saveFormStep(String token, FormRequest request, int step) {
        AdmissionForm form = getPublicForm(token);
        
        modelMapper.map(request, form);
        form.setCurrentStep(step);
        
        return formRepository.save(form);
    }

    public AdmissionForm submitForm(String token) {
        AdmissionForm form = getPublicForm(token);
        
        // Validation logic can be expanded here
        if (form.getStudentName() == null || form.getFatherPhone() == null) {
            throw new RuntimeException("Missing required fields for submission");
        }
        
        form.setStatus(FormStatus.SUBMITTED);
        form.setSubmittedAt(LocalDateTime.now());
        form = formRepository.save(form);
        
        Lead lead = form.getLead();
        lead.setStatus(LeadStatus.FORM_SENT); // or another appropriate state
        leadRepository.save(lead);
        
        // Notify admin mock
        logAdminNotification(form);
        
        return form;
    }
    
    private void logAdminNotification(AdmissionForm form) {
        System.out.println("Form submitted for " + form.getStudentName() + " to " + form.getSchool().getName());
    }

    public AdmissionForm uploadDocument(String token, MultipartFile file, String documentType) {
        FileUtil.validateFileType(file, "image/jpeg", "image/png", "application/pdf");
        FileUtil.validateFileSize(file, 5 * 1024 * 1024); // 5MB limit
        
        AdmissionForm form = getPublicForm(token);
        String url = s3Service.uploadFile(file, "documents/" + form.getId());
        
        switch (documentType) {
            case "aadhaarUrl" -> form.setAadhaarUrl(url);
            case "birthCertUrl" -> form.setBirthCertUrl(url);
            case "tcUrl" -> form.setTcUrl(url);
            case "photoUrl" -> form.setPhotoUrl(url);
            case "marksheetUrl" -> form.setMarksheetUrl(url);
            default -> throw new RuntimeException("Invalid document type");
        }
        
        return formRepository.save(form);
    }

    public void approveForm(UUID formId, UUID reviewerId) {
        AdmissionForm form = formRepository.findById(formId)
                .orElseThrow(() -> new ResourceNotFoundException("AdmissionForm", "id", formId));
        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", reviewerId));
                
        form.setStatus(FormStatus.APPROVED);
        form.setReviewedBy(reviewer);
        form.setReviewedAt(LocalDateTime.now());
        formRepository.save(form);
        
        Lead lead = form.getLead();
        lead.setStatus(LeadStatus.ADMITTED);
        leadRepository.save(lead);
        
        String message = MessageTemplates.ADMISSION_APPROVED
                .replace("{childName}", form.getStudentName() != null ? form.getStudentName() : "your child")
                .replace("{schoolName}", form.getSchool().getName());
        
        whatsAppService.sendTextMessage(lead.getPhone(), message);
    }

    public void rejectForm(UUID formId, String reason, UUID reviewerId) {
        AdmissionForm form = formRepository.findById(formId)
                .orElseThrow(() -> new ResourceNotFoundException("AdmissionForm", "id", formId));
        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", reviewerId));
                
        form.setStatus(FormStatus.REJECTED);
        form.setRejectionReason(reason);
        form.setReviewedBy(reviewer);
        form.setReviewedAt(LocalDateTime.now());
        formRepository.save(form);
        
        Lead lead = form.getLead();
        lead.setStatus(LeadStatus.REJECTED);
        leadRepository.save(lead);
        
        String message = "Dear Parent, unfortunately your admission application for " + 
                form.getSchool().getName() + " could not be approved at this time. Reason: " + reason;
                
        whatsAppService.sendTextMessage(lead.getPhone(), message);
    }
    
    public List<AdmissionForm> getForms(UUID schoolId) {
        return formRepository.findBySchoolIdOrderByCreatedAtDesc(schoolId);
    }
}
