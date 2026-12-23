
package com.college.erp.dto;

import com.college.erp.entity.NotificationType;

import java.time.LocalDateTime;

public record NotificationResponse(

        Long id,

        String title,

        String message,

        NotificationType type,

        Long referenceId,

        boolean read,

        LocalDateTime createdAt,

        LocalDateTime readAt

) {
}
