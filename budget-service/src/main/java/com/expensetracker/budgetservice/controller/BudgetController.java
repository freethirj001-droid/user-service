package com.expensetracker.budgetservice.controller;

import com.expensetracker.budgetservice.dto.BudgetRequest;
import com.expensetracker.budgetservice.dto.BudgetResponse;
import com.expensetracker.budgetservice.dto.EvaluateRequest;
import com.expensetracker.budgetservice.service.BudgetService;
import com.expensetracker.common.security.SecuritySupport;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @GetMapping
    public List<BudgetResponse> list(@RequestParam(required = false) Integer year,
                                     @RequestParam(required = false) Integer month) {
        return budgetService.list(SecuritySupport.currentUser().getUserId(), year, month);
    }

    @PostMapping
    public ResponseEntity<BudgetResponse> upsert(@Valid @RequestBody BudgetRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(budgetService.upsert(SecuritySupport.currentUser().getUserId(), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        budgetService.delete(SecuritySupport.currentUser().getUserId(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/evaluate")
    public ResponseEntity<Void> evaluate(@RequestBody EvaluateRequest request, HttpServletRequest httpRequest) {
        Long userId = SecuritySupport.currentUser().getUserId();
        request.setUserId(userId);
        budgetService.evaluate(request, httpRequest.getHeader("Authorization"));
        return ResponseEntity.accepted().build();
    }
}
