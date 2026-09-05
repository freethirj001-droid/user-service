package com.expensetracker.budgetservice.service;

import com.expensetracker.budgetservice.dto.BudgetResponse;
import com.expensetracker.budgetservice.entity.Budget;
import com.expensetracker.budgetservice.repository.BudgetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {

    @Mock
    private BudgetRepository budgetRepository;
    @Mock
    private RestTemplate restTemplate;
    @InjectMocks
    private BudgetService budgetService;

    @Test
    void marksBudgetExceededWhenSpendPassesLimit() {
        Budget budget = Budget.builder()
                .id(1L)
                .userId(1L)
                .category("ALL")
                .amount(new BigDecimal("100"))
                .currency("USD")
                .year(2026)
                .month(9)
                .alertThresholdPercent(80)
                .build();
        BudgetResponse response = budgetService.toResponse(budget, new BigDecimal("150"));
        assertEquals("EXCEEDED", response.getStatus());
        assertEquals(150, response.getUsedPercent());
    }

    @Test
    void marksWarningAtThreshold() {
        Budget budget = Budget.builder()
                .amount(new BigDecimal("100"))
                .category("FOOD")
                .currency("USD")
                .alertThresholdPercent(80)
                .build();
        assertEquals("WARNING", budgetService.toResponse(budget, new BigDecimal("80")).getStatus());
    }
}
