package com.expensetracker.analyticsservice.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class ExpenseSnapshot {
    private Long id;
    private BigDecimal amount;
    private String currency;
    private String category;
    private String description;
    private List<String> tags;
    private LocalDate expenseDate;
}
