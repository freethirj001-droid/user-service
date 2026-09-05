package com.expensetracker.notificationservice.controller;

import com.expensetracker.common.security.SecuritySupport;
import com.expensetracker.notificationservice.dto.CreateNotificationRequest;
import com.expensetracker.notificationservice.dto.NotificationResponse;
import com.expensetracker.notificationservice.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public List<NotificationResponse> list() {
        return notificationService.list(SecuritySupport.currentUser().getUserId());
    }

    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount() {
        return Map.of("count", notificationService.unreadCount(SecuritySupport.currentUser().getUserId()));
    }

    @PostMapping
    public ResponseEntity<NotificationResponse> create(@Valid @RequestBody CreateNotificationRequest request) {
        Long userId = SecuritySupport.currentUser().getUserId();
        request.setUserId(userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(notificationService.create(request));
    }

    @PatchMapping("/{id}/read")
    public NotificationResponse markRead(@PathVariable Long id) {
        return notificationService.markRead(SecuritySupport.currentUser().getUserId(), id);
    }

    @PostMapping("/read-all")
    public ResponseEntity<Void> markAllRead() {
        notificationService.markAllRead(SecuritySupport.currentUser().getUserId());
        return ResponseEntity.noContent().build();
    }
}
