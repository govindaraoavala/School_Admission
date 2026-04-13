package com.admitease.repository;

import com.admitease.model.Campaign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CampaignRepository extends JpaRepository<Campaign, UUID> {
    List<Campaign> findBySchoolIdOrderByCreatedAtDesc(UUID schoolId);
}
