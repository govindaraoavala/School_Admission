package com.admitease.model;

import com.admitease.enums.CampaignStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "campaigns")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Campaign {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;

    private String name;

    @Column(columnDefinition = "TEXT")
    private String messageTemplate;

    @Builder.Default
    private String language = "en";

    @Column(columnDefinition = "TEXT")
    private String targetPincodes;

    private String waTemplateName;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private CampaignStatus status = CampaignStatus.DRAFT;

    @Builder.Default
    private Integer totalLeads = 0;

    @Builder.Default
    private Integer totalSent = 0;

    @Builder.Default
    private Integer totalDelivered = 0;

    @Builder.Default
    private Integer totalRead = 0;

    @Builder.Default
    private Integer totalResponded = 0;

    @Builder.Default
    private Integer totalConverted = 0;

    private LocalDateTime scheduledAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
