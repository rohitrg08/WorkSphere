package com.worksphere.service;

import com.worksphere.dto.response.ApiMessageResponse;
import com.worksphere.dto.response.NotificationPageResponse;
import com.worksphere.entity.User;
import com.worksphere.enums.NotificationType;
import org.springframework.data.domain.Pageable;

/**
 * Service for creating, reading, marking read, and deleting user notifications.
 */
public interface NotificationService {

    void notify(User recipient, String message, NotificationType type, Long referenceId, String referenceType);

    NotificationPageResponse getUserNotifications(String userEmail, Pageable pageable);

    ApiMessageResponse markAsRead(Long notificationId, String userEmail);

    ApiMessageResponse markAllAsRead(String userEmail);

    ApiMessageResponse deleteNotification(Long notificationId, String userEmail);
}
