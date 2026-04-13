package com.admitease.dto;

import com.admitease.enums.LeadSource;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class LeadRequest {
    @NotBlank(message = "Parent name is required")
    private String parentName;

    @NotBlank(message = "Phone number is required")
    private String phone;

    private String alternatePhone;
    private String area;
    private String pincode;

    private String childName;
    private LocalDate childDob;
    private Integer childAge;
    private String classApplying;
    private String currentSchool;

    private LeadSource source;
}
