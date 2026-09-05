package com.expensetracker.expenseservice.controller;

import com.expensetracker.common.security.SecuritySupport;
import com.expensetracker.expenseservice.dto.ExpenseRequest;
import com.expensetracker.expenseservice.dto.ExpenseResponse;
import com.expensetracker.expenseservice.dto.SpendSummary;
import com.expensetracker.expenseservice.entity.ExpenseCategory;
import com.expensetracker.expenseservice.service.ExpenseService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @GetMapping
    public List<ExpenseResponse> list(@RequestParam(required = false) Integer year,
                                      @RequestParam(required = false) Integer month,
                                      @RequestParam(required = false) ExpenseCategory category) {
        return expenseService.list(SecuritySupport.currentUser().getUserId(), year, month, category);
    }

    @GetMapping("/summary")
    public SpendSummary summary(@RequestParam int year,
                                @RequestParam int month,
                                @RequestParam(required = false) ExpenseCategory category) {
        return expenseService.summary(SecuritySupport.currentUser().getUserId(), category, year, month);
    }

    @PostMapping
    public ResponseEntity<ExpenseResponse> create(@Valid @RequestBody ExpenseRequest request,
                                                  HttpServletRequest httpRequest) {
        ExpenseResponse created = expenseService.create(
                SecuritySupport.currentUser().getUserId(),
                request,
                httpRequest.getHeader("Authorization"));
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ExpenseResponse update(@PathVariable Long id,
                                  @Valid @RequestBody ExpenseRequest request,
                                  HttpServletRequest httpRequest) {
        return expenseService.update(
                SecuritySupport.currentUser().getUserId(),
                id,
                request,
                httpRequest.getHeader("Authorization"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        expenseService.delete(SecuritySupport.currentUser().getUserId(), id);
        return ResponseEntity.noContent().build();
    }
}
