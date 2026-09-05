package com.expensetracker.expenseservice.dto;

import com.expensetracker.expenseservice.entity.ExpenseCategory;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class BudgetEvaluateRequest {
    private Long userId;
    private ExpenseCategory category;
    private int year;
    private int month;
    private BigDecimal categorySpend;
    private BigDecimal monthlySpend;
    private String currency;
}
