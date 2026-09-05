package com.expensetracker.notificationservice.kafka;

import com.expensetracker.notificationservice.dto.CreateNotificationRequest;
import com.expensetracker.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "spring.kafka.bootstrap-servers")
public class BudgetAlertListener {

    private final NotificationService notificationService;

    @KafkaListener(topics = "budget-alerts", groupId = "notification-service")
    public void onBudgetAlert(String message) {
        log.info("Kafka budget-alert received: {}", message);
        CreateNotificationRequest request = new CreateNotificationRequest();
        request.setUserId(0L);
        request.setType("BUDGET_ALERT");
        request.setTitle("Budget alert");
        request.setMessage(message);
        try {
            notificationService.create(request);
        } catch (Exception ex) {
            log.warn("Could not persist kafka notification: {}", ex.getMessage());
        }
    }
}
