
package com.college.erp.controller;

import com.college.erp.dto.NotificationResponse;
import com.college.erp.service.NotificationService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("isAuthenticated()")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService) {

        this.notificationService = notificationService;
    }

    // ==========================================
    // GET MY NOTIFICATIONS
    // ==========================================

    @GetMapping
    public List<NotificationResponse> getMyNotifications() {

        return notificationService.getMyNotifications();
    }

    // ==========================================
    // GET UNREAD COUNT
    // ==========================================

    @GetMapping("/unread-count")
    public Map<String, Long> getUnreadCount() {

        return Map.of(
                "unreadCount",
                notificationService.getUnreadCount()
        );
    }

    // ==========================================
    // MARK ONE NOTIFICATION AS READ
    // ==========================================

    @PatchMapping("/{id}/read")
    public NotificationResponse markAsRead(
            @PathVariable Long id) {

        return notificationService.markAsRead(id);
    }

    // ==========================================
    // MARK ALL NOTIFICATIONS AS READ
    // ==========================================

    @PatchMapping("/read-all")
    public Map<String, Integer> markAllAsRead() {

        return Map.of(
                "updatedCount",
                notificationService.markAllAsRead()
        );
    }
}
