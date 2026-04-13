package com.admitease.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class SchoolResponse {
    private UUID id;
    private String name;
    private String board;
    private String address;
    private String city;
    private String pincode;
    private String phone;
    private String email;
    private String logoUrl;
    private String whatsappNumber;
    private String feeStructure;
    private String facilities;
    private String subscriptionPlan;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
