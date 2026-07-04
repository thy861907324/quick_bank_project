package com.quickbank.payment.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications", indexes = {
        @Index(name = "idx_notification_no", columnList = "notification_no"),
        @Index(name = "idx_order_no", columnList = "order_no"),
        @Index(name = "idx_notification_status", columnList = "notification_status"),
        @Index(name = "idx_notification_type", columnList = "notification_type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "notification_no", unique = true, nullable = false, length = 64)
    private String notificationNo;

    @Column(name = "order_no", nullable = false, length = 64)
    private String orderNo;

    @Column(name = "transaction_no", length = 64)
    private String transactionNo;

    @Column(name = "refund_no", length = 64)
    private String refundNo;

    @Column(name = "notification_type", nullable = false, length = 20)
    private String notificationType;

    @Column(name = "notification_status", nullable = false, length = 20)
    @Builder.Default
    private String notificationStatus = "PENDING";

    @Column(name = "notify_url", nullable = false, length = 500)
    private String notifyUrl;

    @Column(name = "request_data", columnDefinition = "TEXT")
    private String requestData;

    @Column(name = "response_data", columnDefinition = "TEXT")
    private String responseData;

    @Column(name = "response_code", length = 20)
    private String responseCode;

    @Column(name = "response_message", length = 500)
    private String responseMessage;

    @Column(name = "retry_count", nullable = false)
    @Builder.Default
    private Integer retryCount = 0;

    @Column(name = "max_retry_count", nullable = false)
    @Builder.Default
    private Integer maxRetryCount = 5;

    @Column(name = "next_retry_time")
    private LocalDateTime nextRetryTime;

    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;

    @Column(name = "complete_time")
    private LocalDateTime completeTime;

    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private String status = "ACTIVE";

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (createTime == null) {
            createTime = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}