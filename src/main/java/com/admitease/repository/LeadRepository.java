package com.admitease.repository;

import com.admitease.enums.LeadStatus;
import com.admitease.model.Lead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LeadRepository extends JpaRepository<Lead, UUID> {
    List<Lead> findBySchoolId(UUID schoolId);
    List<Lead> findBySchoolIdAndStatus(UUID schoolId, LeadStatus status);
    List<Lead> findByStatusInAndLastContactedBefore(List<LeadStatus> statuses, LocalDateTime date);
    Optional<Lead> findByPhone(String phone);
    Optional<Lead> findByIdAndSchoolId(UUID id, UUID schoolId);
    int countBySchoolId(UUID schoolId);
    int countBySchoolIdAndStatus(UUID schoolId, LeadStatus status);
}
