package com.expensetracker.budgetservice.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NotificationRequest {
    private Long userId;
    private String type;
    private String title;
    private String message;
}
