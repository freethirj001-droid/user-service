package com.expensetracker.analyticsservice.controller;

import com.expensetracker.analyticsservice.dto.DashboardResponse;
import com.expensetracker.analyticsservice.service.AnalyticsService;
import com.expensetracker.common.security.SecuritySupport;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    public DashboardResponse dashboard(HttpServletRequest request) {
        SecuritySupport.currentUser();
        return analyticsService.dashboard(request.getHeader("Authorization"),
                SecuritySupport.currentUser().getUserId());
    }

    @GetMapping("/export")
    public ResponseEntity<String> export(HttpServletRequest request) {
        String csv = analyticsService.exportCsv(request.getHeader("Authorization"));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=expenses.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}
