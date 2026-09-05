package com.expensetracker.budgetservice.service;

import com.expensetracker.budgetservice.dto.BudgetRequest;
import com.expensetracker.budgetservice.dto.BudgetResponse;
import com.expensetracker.budgetservice.dto.EvaluateRequest;
import com.expensetracker.budgetservice.dto.NotificationRequest;
import com.expensetracker.budgetservice.entity.Budget;
import com.expensetracker.budgetservice.repository.BudgetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final RestTemplate restTemplate;

    @Value("${app.notification-service-url}")
    private String notificationServiceUrl;

    private final Map<String, Long> lastAlertAt = new ConcurrentHashMap<>();

    public List<BudgetResponse> list(Long userId, Integer year, Integer month) {
        List<Budget> budgets = (year != null && month != null)
                ? budgetRepository.findByUserIdAndYearAndMonth(userId, year, month)
                : budgetRepository.findByUserIdOrderByYearDescMonthDesc(userId);
        return budgets.stream().map(b -> toResponse(b, BigDecimal.ZERO)).toList();
    }

    @Transactional
    public BudgetResponse upsert(Long userId, BudgetRequest request) {
        String category = normalizeCategory(request.getCategory());
        Budget budget = budgetRepository
                .findByUserIdAndCategoryAndYearAndMonth(userId, category, request.getYear(), request.getMonth())
                .orElseGet(() -> Budget.builder()
                        .userId(userId)
                        .category(category)
                        .year(request.getYear())
                        .month(request.getMonth())
                        .createdAt(LocalDateTime.now())
                        .build());
        budget.setAmount(request.getAmount());
        budget.setCurrency(request.getCurrency() == null ? "USD" : request.getCurrency().toUpperCase());
        budget.setAlertThresholdPercent(request.getAlertThresholdPercent() == null ? 80 : request.getAlertThresholdPercent());
        return toResponse(budgetRepository.save(budget), BigDecimal.ZERO);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Budget budget = budgetRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Budget not found"));
        budgetRepository.delete(budget);
    }

    public void evaluate(EvaluateRequest request, String bearerToken) {
        Long userId = request.getUserId();
        List<Budget> budgets = budgetRepository.findByUserIdAndYearAndMonth(userId, request.getYear(), request.getMonth());
        for (Budget budget : budgets) {
            BigDecimal spent = isOverall(budget.getCategory()) ? nvl(request.getMonthlySpend()) : nvl(request.getCategorySpend());
            if (!isOverall(budget.getCategory()) && request.getCategory() != null
                    && !budget.getCategory().equalsIgnoreCase(request.getCategory())) {
                continue;
            }
            int used = percent(spent, budget.getAmount());
            if (used >= budget.getAlertThresholdPercent()) {
                maybeNotify(budget, spent, used, bearerToken);
            }
        }
    }

    public BudgetResponse toResponse(Budget budget, BigDecimal spent) {
        BigDecimal remaining = budget.getAmount().subtract(nvl(spent)).max(BigDecimal.ZERO);
        int used = percent(spent, budget.getAmount());
        String status = used >= 100 ? "EXCEEDED" : used >= budget.getAlertThresholdPercent() ? "WARNING" : "OK";
        return BudgetResponse.builder()
                .id(budget.getId())
                .userId(budget.getUserId())
                .category(budget.getCategory())
                .amount(budget.getAmount())
                .currency(budget.getCurrency())
                .year(budget.getYear())
                .month(budget.getMonth())
                .alertThresholdPercent(budget.getAlertThresholdPercent())
                .spent(nvl(spent))
                .remaining(remaining)
                .usedPercent(used)
                .status(status)
                .build();
    }

    private void maybeNotify(Budget budget, BigDecimal spent, int used, String bearerToken) {
        String key = budget.getId() + ":" + used / 10;
        long now = System.currentTimeMillis();
        Long last = lastAlertAt.get(key);
        if (last != null && now - last < 60_000) {
            return;
        }
        lastAlertAt.put(key, now);
        boolean exceeded = used >= 100;
        NotificationRequest payload = NotificationRequest.builder()
                .userId(budget.getUserId())
                .type(exceeded ? "BUDGET_EXCEEDED" : "BUDGET_WARNING")
                .title(exceeded ? "Budget exceeded" : "Budget warning")
                .message(String.format("%s budget for %d-%02d is at %d%% (spent %s of %s %s).",
                        budget.getCategory(), budget.getYear(), budget.getMonth(), used,
                        spent, budget.getAmount(), budget.getCurrency()))
                .build();
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (bearerToken != null) {
                headers.set("Authorization", bearerToken);
            }
            restTemplate.postForEntity(notificationServiceUrl + "/api/notifications",
                    new HttpEntity<>(payload, headers), Void.class);
        } catch (Exception ex) {
            log.warn("Notification dispatch failed: {}", ex.getMessage());
        }
    }

    private String normalizeCategory(String category) {
        if (category == null || category.isBlank() || "ALL".equalsIgnoreCase(category)) {
            return "ALL";
        }
        return category.toUpperCase();
    }

    private boolean isOverall(String category) {
        return "ALL".equalsIgnoreCase(category);
    }

    private int percent(BigDecimal spent, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) {
            return 0;
        }
        return nvl(spent).multiply(BigDecimal.valueOf(100)).divide(amount, 0, RoundingMode.HALF_UP).intValue();
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
