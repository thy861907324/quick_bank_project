package com.quickbank.payment.repository;

import com.quickbank.payment.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Optional<Notification> findByNotificationNo(String notificationNo);

    List<Notification> findByOrderNo(String orderNo);

    List<Notification> findByNotificationType(String notificationType);

    List<Notification> findByNotificationStatus(String notificationStatus);

    @Query("SELECT n FROM Notification n WHERE n.notificationStatus = 'PENDING' AND (n.nextRetryTime IS NULL OR n.nextRetryTime <= :now) ORDER BY n.createTime ASC")
    List<Notification> findPendingNotifications(@Param("now") LocalDateTime now);

    @Query("SELECT n FROM Notification n WHERE n.notificationStatus = 'PENDING' AND n.retryCount < n.maxRetryCount AND (n.nextRetryTime IS NULL OR n.nextRetryTime <= :now) ORDER BY n.createTime ASC")
    List<Notification> findRetryableNotifications(@Param("now") LocalDateTime now);

    boolean existsByNotificationNo(String notificationNo);
}