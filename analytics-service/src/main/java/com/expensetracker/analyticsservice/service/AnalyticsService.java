package com.expensetracker.analyticsservice.service;

import com.expensetracker.analyticsservice.dto.DashboardResponse;
import com.expensetracker.analyticsservice.dto.ExpenseSnapshot;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final RestTemplate restTemplate;

    @Value("${app.expense-service-url}")
    private String expenseServiceUrl;

    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();

    public DashboardResponse dashboard(String bearerToken, Long userId) {
        String key = "dash:" + userId;
        CacheEntry cached = cache.get(key);
        if (cached != null && System.currentTimeMillis() - cached.createdAt < 30_000) {
            return cached.response;
        }
        DashboardResponse response = build(loadExpenses(bearerToken));
        cache.put(key, new CacheEntry(response, System.currentTimeMillis()));
        return response;
    }

    public String exportCsv(String bearerToken) {
        List<ExpenseSnapshot> expenses = loadExpenses(bearerToken);
        StringBuilder sb = new StringBuilder("date,category,description,amount,currency\n");
        expenses.stream()
                .sorted(Comparator.comparing(ExpenseSnapshot::getExpenseDate, Comparator.nullsLast(Comparator.naturalOrder())))
                .forEach(e -> sb.append(e.getExpenseDate()).append(',')
                        .append(e.getCategory()).append(',')
                        .append(quote(e.getDescription())).append(',')
                        .append(e.getAmount()).append(',')
                        .append(e.getCurrency()).append('\n'));
        return sb.toString();
    }

    private DashboardResponse build(List<ExpenseSnapshot> expenses) {
        YearMonth thisMonth = YearMonth.now();
        YearMonth lastMonth = thisMonth.minusMonths(1);
        BigDecimal thisTotal = sumFor(expenses, thisMonth);
        BigDecimal lastTotal = sumFor(expenses, lastMonth);
        BigDecimal change = lastTotal.compareTo(BigDecimal.ZERO) == 0
                ? (thisTotal.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(100))
                : thisTotal.subtract(lastTotal).multiply(BigDecimal.valueOf(100))
                .divide(lastTotal, 1, RoundingMode.HALF_UP);

        Map<String, BigDecimal> byCategory = expenses.stream()
                .filter(e -> e.getExpenseDate() != null && YearMonth.from(e.getExpenseDate()).equals(thisMonth))
                .collect(Collectors.groupingBy(
                        e -> e.getCategory() == null ? "OTHER" : e.getCategory(),
                        LinkedHashMap::new,
                        Collectors.reducing(BigDecimal.ZERO, ExpenseSnapshot::getAmount, BigDecimal::add)));

        List<DashboardResponse.TrendPoint> trend = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = thisMonth.minusMonths(i);
            trend.add(DashboardResponse.TrendPoint.builder()
                    .label(ym.format(DateTimeFormatter.ofPattern("MMM yyyy")))
                    .year(ym.getYear())
                    .month(ym.getMonthValue())
                    .total(sumFor(expenses, ym))
                    .build());
        }

        List<DashboardResponse.RecentExpense> recent = expenses.stream()
                .sorted(Comparator.comparing(ExpenseSnapshot::getExpenseDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(5)
                .map(e -> DashboardResponse.RecentExpense.builder()
                        .description(e.getDescription())
                        .category(e.getCategory())
                        .amount(e.getAmount())
                        .date(e.getExpenseDate() == null ? "" : e.getExpenseDate().toString())
                        .build())
                .toList();

        return DashboardResponse.builder()
                .thisMonthTotal(thisTotal)
                .lastMonthTotal(lastTotal)
                .changePercent(change)
                .byCategory(byCategory)
                .monthlyTrend(trend)
                .recent(recent)
                .build();
    }

    private BigDecimal sumFor(List<ExpenseSnapshot> expenses, YearMonth ym) {
        return expenses.stream()
                .filter(e -> e.getExpenseDate() != null && YearMonth.from(e.getExpenseDate()).equals(ym))
                .map(e -> e.getAmount() == null ? BigDecimal.ZERO : e.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<ExpenseSnapshot> loadExpenses(String bearerToken) {
        HttpHeaders headers = new HttpHeaders();
        if (bearerToken != null) {
            headers.set("Authorization", bearerToken);
        }
        List<ExpenseSnapshot> body = restTemplate.exchange(
                expenseServiceUrl + "/api/expenses",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                new ParameterizedTypeReference<List<ExpenseSnapshot>>() {
                }).getBody();
        return body == null ? List.of() : body;
    }

    private String quote(String value) {
        if (value == null) {
            return "";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private record CacheEntry(DashboardResponse response, long createdAt) {
    }
}
