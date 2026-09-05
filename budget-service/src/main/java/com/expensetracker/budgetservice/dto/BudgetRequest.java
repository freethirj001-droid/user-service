package com.expensetracker.budgetservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BudgetRequest {
    private String category;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal amount;

    private String currency;

    @NotNull
    private Integer year;

    @NotNull
    @Min(1)
    @Max(12)
    private Integer month;

    @Min(1)
    @Max(100)
    private Integer alertThresholdPercent;
}
