package com.expensetracker.expenseservice.dto;

import com.expensetracker.expenseservice.entity.ExpenseCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class ExpenseRequest {
    @NotNull
    @DecimalMin("0.01")
    private BigDecimal amount;

    private String currency;

    @NotNull
    private ExpenseCategory category;

    @NotBlank
    private String description;

    private List<String> tags;

    @NotNull
    private LocalDate expenseDate;
}
