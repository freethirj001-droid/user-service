package com.expensetracker.budgetservice.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class BudgetResponse {
    private Long id;
    private Long userId;
    private String category;
    private BigDecimal amount;
    private String currency;
    private int year;
    private int month;
    private int alertThresholdPercent;
    private BigDecimal spent;
    private BigDecimal remaining;
    private int usedPercent;
    private String status;
}
