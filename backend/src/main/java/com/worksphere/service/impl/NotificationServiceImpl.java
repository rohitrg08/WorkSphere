package com.worksphere.service.impl;

import com.worksphere.dto.response.ApiMessageResponse;
import com.worksphere.dto.response.NotificationPageResponse;
import com.worksphere.dto.response.NotificationResponse;
import com.worksphere.entity.Notification;
import com.worksphere.entity.User;
import com.worksphere.enums.NotificationType;
import com.worksphere.exception.ResourceNotFoundException;
import com.worksphere.exception.UnauthorizedException;
import com.worksphere.mapper.NotificationMapper;
import com.worksphere.repository.NotificationRepository;
import com.worksphere.repository.UserRepository;
import com.worksphere.service.NotificationService;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Default implementation of {@link NotificationService}.
 */
@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final NotificationMapper notificationMapper;

    public NotificationServiceImpl(
            NotificationRepository notificationRepository,
            UserRepository userRepository,
            NotificationMapper notificationMapper
    ) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.notificationMapper = notificationMapper;
    }

    @Override
    @Transactional
    public void notify(User recipient, String message, NotificationType type, Long referenceId, String referenceType) {
        if (recipient == null) {
            return;
        }
        Notification notification = new Notification();
        notification.setUser(recipient);
        notification.setMessage(message);
        notification.setNotificationType(type);
        notification.setRead(false);
        notification.setReferenceId(referenceId);
        notification.setReferenceType(referenceType);
        notificationRepository.save(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationPageResponse getUserNotifications(String userEmail, Pageable pageable) {
        User user = findUserByEmail(userEmail);
        Page<Notification> page = notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable);
        long unreadCount = notificationRepository.countByUserIdAndReadFalse(user.getId());

        List<NotificationResponse> items = page.getContent().stream()
                .map(notificationMapper::toResponse)
                .toList();

        NotificationPageResponse response = new NotificationPageResponse();
        response.setContent(items);
        response.setUnreadCount(unreadCount);
        response.setPage(page.getNumber());
        response.setSize(page.getSize());
        response.setTotalElements(page.getTotalElements());
        response.setTotalPages(page.getTotalPages());
        response.setLast(page.isLast());
        return response;
    }

    @Override
    @Transactional
    public ApiMessageResponse markAsRead(Long notificationId, String userEmail) {
        User user = findUserByEmail(userEmail);
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notificationId));

        if (!notification.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("You cannot modify another user's notification");
        }
        notification.setRead(true);
        notificationRepository.save(notification);
        return new ApiMessageResponse("Notification marked as read");
    }

    @Override
    @Transactional
    public ApiMessageResponse markAllAsRead(String userEmail) {
        User user = findUserByEmail(userEmail);
        notificationRepository.markAllAsReadByUserId(user.getId());
        return new ApiMessageResponse("All notifications marked as read");
    }

    @Override
    @Transactional
    public ApiMessageResponse deleteNotification(Long notificationId, String userEmail) {
        User user = findUserByEmail(userEmail);
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notificationId));

        if (!notification.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("You cannot delete another user's notification");
        }
        notificationRepository.delete(notification);
        return new ApiMessageResponse("Notification deleted");
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }
}
