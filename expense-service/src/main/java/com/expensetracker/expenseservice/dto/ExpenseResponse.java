package com.expensetracker.expenseservice.dto;

import com.expensetracker.expenseservice.entity.ExpenseCategory;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ExpenseResponse {
    private Long id;
    private Long userId;
    private BigDecimal amount;
    private String currency;
    private ExpenseCategory category;
    private String description;
    private List<String> tags;
    private LocalDate expenseDate;
    private LocalDateTime createdAt;
}
