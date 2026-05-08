package com.admitease.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "schools")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class School {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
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

    @Column(columnDefinition = "TEXT")
    private String feeStructure;

    @Column(precision = 10, scale = 2)
    private BigDecimal applicationFee;

    @Column(columnDefinition = "TEXT")
    private String facilities;

    @Builder.Default
    private String subscriptionPlan = "BASIC";

    private LocalDateTime subscriptionExpiry;

    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
