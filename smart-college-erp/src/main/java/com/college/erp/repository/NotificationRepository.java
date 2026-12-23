
package com.college.erp.repository;

import com.college.erp.entity.Notification;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    // Get latest 20 notifications of a user

    List<Notification>
    findTop20ByUserIdOrderByCreatedAtDescIdDesc(
            Long userId
    );


    // Count unread notifications

    long countByUserIdAndReadFalse(Long userId);


    // Find a notification belonging to a specific user

    Optional<Notification> findByIdAndUserId(
            Long id,
            Long userId
    );


    // Mark all unread notifications as read

    @Modifying(clearAutomatically = true,
            flushAutomatically = true)
    @Query("""
        UPDATE Notification n
        SET n.read = true,
            n.readAt = :readAt
        WHERE n.user.id = :userId
        AND n.read = false
        """)
    int markAllAsRead(
            @Param("userId") Long userId,
            @Param("readAt") LocalDateTime readAt
    );

}
