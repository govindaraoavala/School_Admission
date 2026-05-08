package com.admitease.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class PaymentsDataResponse {
    private List<PaymentDTO> transactions;
    private BigDecimal totalCollected;
    private BigDecimal thisMonth;
    private BigDecimal pending;
    private BigDecimal refunded;
    private List<MonthlyCollection> monthlyData;
}
