package com.expensetracker.expenseservice.service;

import com.expensetracker.expenseservice.dto.BudgetEvaluateRequest;
import com.expensetracker.expenseservice.dto.ExpenseRequest;
import com.expensetracker.expenseservice.dto.ExpenseResponse;
import com.expensetracker.expenseservice.dto.SpendSummary;
import com.expensetracker.expenseservice.entity.Expense;
import com.expensetracker.expenseservice.entity.ExpenseCategory;
import com.expensetracker.expenseservice.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final RestTemplate restTemplate;
    private final ObjectProvider<KafkaTemplate<String, String>> kafkaTemplate;

    @Value("${app.kafka-enabled:false}")
    private boolean kafkaEnabled;

    @Value("${app.budget-service-url}")
    private String budgetServiceUrl;

    public List<ExpenseResponse> list(Long userId, Integer year, Integer month, ExpenseCategory category) {
        List<Expense> expenses;
        if (year != null && month != null) {
            YearMonth ym = YearMonth.of(year, month);
            expenses = expenseRepository.findByUserIdAndExpenseDateBetweenOrderByExpenseDateDesc(
                    userId, ym.atDay(1), ym.atEndOfMonth());
        } else {
            expenses = expenseRepository.findByUserIdOrderByExpenseDateDesc(userId);
        }
        return expenses.stream()
                .filter(e -> category == null || e.getCategory() == category)
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ExpenseResponse create(Long userId, ExpenseRequest request, String bearerToken) {
        Expense expense = Expense.builder()
                .userId(userId)
                .amount(request.getAmount())
                .currency(defaultCurrency(request.getCurrency()))
                .category(request.getCategory())
                .description(request.getDescription())
                .tags(request.getTags() == null ? List.of() : request.getTags())
                .expenseDate(request.getExpenseDate())
                .createdAt(LocalDateTime.now())
                .build();
        Expense saved = expenseRepository.save(expense);
        notifyBudget(saved, bearerToken);
        return toResponse(saved);
    }

    @Transactional
    public ExpenseResponse update(Long userId, Long id, ExpenseRequest request, String bearerToken) {
        Expense expense = expenseRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Expense not found"));
        expense.setAmount(request.getAmount());
        expense.setCurrency(defaultCurrency(request.getCurrency()));
        expense.setCategory(request.getCategory());
        expense.setDescription(request.getDescription());
        expense.setTags(request.getTags() == null ? List.of() : request.getTags());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setUpdatedAt(LocalDateTime.now());
        Expense saved = expenseRepository.save(expense);
        notifyBudget(saved, bearerToken);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Expense expense = expenseRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Expense not found"));
        expenseRepository.delete(expense);
    }

    public SpendSummary summary(Long userId, ExpenseCategory category, int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        BigDecimal monthly = expenseRepository.sumByUserAndDateRange(userId, start, end);
        BigDecimal categorySpend = category == null
                ? monthly
                : expenseRepository.sumByUserCategoryAndDateRange(userId, category, start, end);
        return new SpendSummary(categorySpend, monthly);
    }

    private void notifyBudget(Expense expense, String bearerToken) {
        YearMonth ym = YearMonth.from(expense.getExpenseDate());
        SpendSummary spend = summary(expense.getUserId(), expense.getCategory(), ym.getYear(), ym.getMonthValue());
        BudgetEvaluateRequest payload = BudgetEvaluateRequest.builder()
                .userId(expense.getUserId())
                .category(expense.getCategory())
                .year(ym.getYear())
                .month(ym.getMonthValue())
                .categorySpend(spend.getCategorySpend())
                .monthlySpend(spend.getMonthlySpend())
                .currency(expense.getCurrency())
                .build();

        KafkaTemplate<String, String> kafka = kafkaTemplate.getIfAvailable();
        if (kafkaEnabled && kafka != null) {
            try {
                kafka.send("expense-events", expense.getUserId().toString(),
                        "{\"type\":\"EXPENSE_CHANGED\",\"userId\":" + expense.getUserId() + "}");
            } catch (Exception ex) {
                log.warn("Kafka publish failed, falling back to REST: {}", ex.getMessage());
                callBudgetService(payload, bearerToken);
            }
            return;
        }
        callBudgetService(payload, bearerToken);
    }

    private void callBudgetService(BudgetEvaluateRequest payload, String bearerToken) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (bearerToken != null) {
                headers.set("Authorization", bearerToken);
            }
            restTemplate.postForEntity(budgetServiceUrl + "/api/budgets/evaluate",
                    new HttpEntity<>(payload, headers), Void.class);
        } catch (Exception ex) {
            log.warn("Budget evaluation skipped: {}", ex.getMessage());
        }
    }

    private String defaultCurrency(String currency) {
        return currency == null || currency.isBlank() ? "USD" : currency.toUpperCase();
    }

    private ExpenseResponse toResponse(Expense expense) {
        return ExpenseResponse.builder()
                .id(expense.getId())
                .userId(expense.getUserId())
                .amount(expense.getAmount())
                .currency(expense.getCurrency())
                .category(expense.getCategory())
                .description(expense.getDescription())
                .tags(expense.getTags())
                .expenseDate(expense.getExpenseDate())
                .createdAt(expense.getCreatedAt())
                .build();
    }
}
