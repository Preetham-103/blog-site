package com.blogsite.engagementservice.service;

import com.blogsite.engagementservice.dto.NotificationRequest;
import com.blogsite.engagementservice.dto.NotificationResponse;
import com.blogsite.engagementservice.entity.Notification;
import com.blogsite.engagementservice.exception.ResourceNotFoundException;
import com.blogsite.engagementservice.exception.UnauthorizedActionException;
import com.blogsite.engagementservice.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public NotificationResponse send(NotificationRequest request) {
        Notification saved = notificationRepository.save(
                new Notification(request.userId(), request.message().trim()));
        return NotificationResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getForUser(Long userId) {
        return notificationRepository.findByUserIdOrderByTimestampDesc(userId).stream()
                .map(NotificationResponse::from)
                .toList();
    }

    @Transactional
    public NotificationResponse markAsRead(Long notificationId, Long userId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id " + notificationId));
        if (!n.getUserId().equals(userId)) {
            throw new UnauthorizedActionException("You can update only your own notifications");
        }
        n.setRead(true);
        return NotificationResponse.from(notificationRepository.save(n));
    }
}
