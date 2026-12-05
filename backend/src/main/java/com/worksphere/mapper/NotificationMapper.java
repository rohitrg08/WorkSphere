package com.worksphere.mapper;

import com.worksphere.dto.response.NotificationResponse;
import com.worksphere.entity.Notification;
import org.springframework.stereotype.Component;

/**
 * Maps {@link Notification} entities to {@link NotificationResponse} DTOs.
 */
@Component
public class NotificationMapper {

    public NotificationResponse toResponse(Notification notification) {
        if (notification == null) {
            return null;
        }
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setMessage(notification.getMessage());
        response.setType(notification.getNotificationType());
        response.setRead(notification.isRead());
        response.setReferenceId(notification.getReferenceId());
        response.setReferenceType(notification.getReferenceType());
        response.setCreatedAt(notification.getCreatedAt());
        return response;
    }
}
