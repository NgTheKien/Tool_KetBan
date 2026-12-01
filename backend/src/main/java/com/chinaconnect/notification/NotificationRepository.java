package com.chinaconnect.notification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    @Query("select n from Notification n where n.userId is null or n.userId = :userId")
    Page<Notification> forUser(Long userId, Pageable pageable);

    @Query("select count(n) from Notification n where (n.userId is null or n.userId = :userId) and n.readAt is null")
    long unreadForUser(Long userId);
}
