package com.expensetracker.budgetservice.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class EvaluateRequest {
    private Long userId;
    private String category;
    private int year;
    private int month;
    private BigDecimal categorySpend;
    private BigDecimal monthlySpend;
    private String currency;
}
