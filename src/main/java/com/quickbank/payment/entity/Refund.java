package com.quickbank.payment.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "refunds", indexes = {
        @Index(name = "idx_refund_no", columnList = "refund_no"),
        @Index(name = "idx_order_no", columnList = "order_no"),
        @Index(name = "idx_user_id", columnList = "user_id"),
        @Index(name = "idx_refund_status", columnList = "refund_status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Refund {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "refund_no", unique = true, nullable = false, length = 64)
    private String refundNo;

    @Column(name = "order_no", nullable = false, length = 64)
    private String orderNo;

    @Column(name = "transaction_no", nullable = false, length = 64)
    private String transactionNo;

    @Column(name = "user_id", nullable = false, length = 64)
    private String userId;

    @Column(name = "merchant_id", length = 64)
    private String merchantId;

    @Column(name = "refund_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal refundAmount;

    @Column(name = "original_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal originalAmount;

    @Column(name = "refund_status", nullable = false, length = 20)
    @Builder.Default
    private String refundStatus = "APPLIED";

    @Column(name = "audit_status", nullable = false, length = 20)
    @Builder.Default
    private String auditStatus = "PENDING";

    @Column(name = "refund_reason", length = 500)
    private String refundReason;

    @Column(name = "channel", nullable = false, length = 20)
    private String channel;

    @Column(name = "channel_refund_no", length = 128)
    private String channelRefundNo;

    @Column(name = "expected_arrival_time")
    private LocalDateTime expectedArrivalTime;

    @Column(name = "audit_user_id", length = 64)
    private String auditUserId;

    @Column(name = "audit_time")
    private LocalDateTime auditTime;

    @Column(name = "audit_remark", length = 500)
    private String auditRemark;

    @Column(name = "response_code", length = 20)
    private String responseCode;

    @Column(name = "response_message", length = 500)
    private String responseMessage;

    @Column(name = "error_code", length = 50)
    private String errorCode;

    @Column(name = "error_message", length = 500)
    private String errorMessage;

    @Column(name = "retry_count", nullable = false)
    @Builder.Default
    private Integer retryCount = 0;

    @Column(name = "max_retry_count", nullable = false)
    @Builder.Default
    private Integer maxRetryCount = 3;

    @Column(name = "apply_time", nullable = false)
    private LocalDateTime applyTime;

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
        if (applyTime == null) {
            applyTime = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}