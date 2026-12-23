
package com.college.erp.service;

import com.college.erp.dto.NotificationResponse;
import com.college.erp.entity.Notification;
import com.college.erp.entity.NotificationType;
import com.college.erp.entity.User;
import com.college.erp.repository.NotificationRepository;
import com.college.erp.repository.UserRepository;
import com.college.erp.exception.ResourceNotFoundException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.college.erp.entity.Role;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    private static final ZoneId IST =
            ZoneId.of("Asia/Kolkata");

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    // ==========================================
    // CREATE NOTIFICATION
    // ==========================================

    @Transactional
    public void createNotification(
            Long userId,
            String title,
            String message,
            NotificationType type,
            Long referenceId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Notification recipient not found"));

        Notification notification = new Notification(
                user,
                title,
                message,
                type,
                referenceId
        );

        notificationRepository.save(notification);
    }

    // ==========================================
// CREATE NOTIFICATIONS FOR A ROLE
// ==========================================

    @Transactional
    public void notifyRole(
            Role role,
            String title,
            String message,
            NotificationType type,
            Long referenceId) {

        List<User> users = userRepository.findByRole(role);

        List<Notification> notifications = users.stream()
                .map(user -> new Notification(
                        user,
                        title,
                        message,
                        type,
                        referenceId
                ))
                .toList();

        notificationRepository.saveAll(notifications);
    }
    // ==========================================
    // GET CURRENT USER'S NOTIFICATIONS
    // ==========================================

    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications() {

        User user = getCurrentUser();

        return notificationRepository
                .findTop20ByUserIdOrderByCreatedAtDescIdDesc(
                        user.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // ==========================================
    // GET UNREAD COUNT
    // ==========================================

    @Transactional(readOnly = true)
    public long getUnreadCount() {

        User user = getCurrentUser();

        return notificationRepository
                .countByUserIdAndReadFalse(user.getId());
    }

    // ==========================================
    // MARK ONE NOTIFICATION AS READ
    // ==========================================

    @Transactional
    public NotificationResponse markAsRead(Long id) {

        User user = getCurrentUser();

        Notification notification =
                notificationRepository
                        .findByIdAndUserId(id, user.getId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Notification not found"));

        notification.markAsRead();

        return convertToResponse(notification);
    }

    // ==========================================
    // MARK ALL NOTIFICATIONS AS READ
    // ==========================================

    @Transactional
    public int markAllAsRead() {

        User user = getCurrentUser();

        return notificationRepository.markAllAsRead(
                user.getId(),
                LocalDateTime.now(IST)
        );
    }

    // ==========================================
    // GET AUTHENTICATED USER
    // ==========================================

    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken) {

            throw new AccessDeniedException(
                    "User is not authenticated");
        }

        return userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "User account not found"));
    }

    // ==========================================
    // ENTITY TO DTO CONVERSION
    // ==========================================

    private NotificationResponse convertToResponse(
            Notification notification) {

        return new NotificationResponse(
                notification.getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getType(),
                notification.getReferenceId(),
                notification.isRead(),
                notification.getCreatedAt(),
                notification.getReadAt()
        );
    }
}
