package com.admitease.dto;

import com.admitease.enums.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class PaymentDTO {
    private UUID id;
    private String studentName;
    private String parentPhone;
    private BigDecimal amount;
    private String amountFormatted;
    private String method;
    private String date;
    private PaymentStatus status;
}
