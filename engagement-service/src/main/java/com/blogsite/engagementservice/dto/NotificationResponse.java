package com.blogsite.engagementservice.dto;

import com.blogsite.engagementservice.entity.Notification;
import java.time.LocalDateTime;

public record NotificationResponse(Long notificationId, Long userId, String message,
                                   LocalDateTime timestamp, boolean read) {

    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n.getNotificationId(), n.getUserId(), n.getMessage(),
                n.getTimestamp(), n.isRead());
    }
}
