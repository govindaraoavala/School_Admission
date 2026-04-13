package com.admitease.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class FormRequest {
    private String studentName;
    private LocalDate dob;
    private String gender;
    private String bloodGroup;
    private String nationality;
    private String religion;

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
}
