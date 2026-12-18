package com.blogsite.engagementservice.controller;

import com.blogsite.engagementservice.dto.NotificationRequest;
import com.blogsite.engagementservice.dto.NotificationResponse;
import com.blogsite.engagementservice.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    public ResponseEntity<NotificationResponse> send(@Valid @RequestBody NotificationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(notificationService.send(request));
    }

    @GetMapping("/user/{userId}")
    public List<NotificationResponse> getForUser(@PathVariable Long userId) {
        return notificationService.getForUser(userId);
    }

    @PatchMapping("/{notificationId}/read")
    public NotificationResponse markAsRead(@PathVariable Long notificationId, @RequestParam Long userId) {
        return notificationService.markAsRead(notificationId, userId);
    }
}
