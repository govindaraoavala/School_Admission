package com.admitease.repository;

import com.admitease.enums.PaymentStatus;
import com.admitease.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);
    List<Payment> findBySchoolIdOrderByCreatedAtDesc(UUID schoolId);
    
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.school.id = :schoolId AND p.status = :status")
    BigDecimal sumAmountBySchoolIdAndStatus(@Param("schoolId") UUID schoolId, @Param("status") PaymentStatus status);
}
