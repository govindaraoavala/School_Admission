package com.admitease.model;

import com.admitease.enums.FormStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "admission_forms")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdmissionForm {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lead_id", nullable = false)
    private Lead lead;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;

    @Column(unique = true, nullable = false)
    private String formToken;

    private String studentName;
    private LocalDate dob;
    private String gender;
    private String bloodGroup;

    @Builder.Default
    private String nationality = "Indian";

    private String religion;

    @Column(columnDefinition = "TEXT")
    private String address;

    private String city;
    private String pincode;

    private String fatherName;
    private String fatherPhone;
    private String fatherOccupation;

    private String motherName;
    private String motherPhone;
    private String motherOccupation;

    private String classApplying;
    private String previousSchool;
    private String previousClass;
    private String previousPercentage;

    private String aadhaarUrl;
    private String birthCertUrl;
    private String tcUrl;
    private String photoUrl;
    private String marksheetUrl;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private FormStatus status = FormStatus.DRAFT;

    @Builder.Default
    private Integer currentStep = 1;

    private LocalDateTime submittedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    private LocalDateTime reviewedAt;

    @Column(columnDefinition = "TEXT")
    private String rejectionReason;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
