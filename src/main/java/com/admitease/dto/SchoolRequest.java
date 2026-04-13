package com.admitease.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SchoolRequest {
    @NotBlank(message = "School name is required")
    private String name;
    private String board;
    private String address;
    private String city;
    private String pincode;
    private String phone;
    private String email;
    private String whatsappNumber;
    private String feeStructure;
    private String facilities;
}
