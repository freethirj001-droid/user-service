package com.expensetracker.expenseservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class SpendSummary {
    private BigDecimal categorySpend;
    private BigDecimal monthlySpend;
}
