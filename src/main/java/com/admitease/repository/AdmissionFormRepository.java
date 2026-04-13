package com.admitease.repository;

import com.admitease.model.AdmissionForm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AdmissionFormRepository extends JpaRepository<AdmissionForm, UUID> {
    Optional<AdmissionForm> findByFormToken(String formToken);
    List<AdmissionForm> findBySchoolIdOrderByCreatedAtDesc(UUID schoolId);
}
