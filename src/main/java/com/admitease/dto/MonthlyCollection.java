package com.admitease.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class MonthlyCollection {
    private String month;
    private BigDecimal amount;
}
