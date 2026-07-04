package com.quickbank.payment.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders", indexes = {
        @Index(name = "idx_order_no", columnList = "order_no"),
        @Index(name = "idx_user_id", columnList = "user_id"),
        @Index(name = "idx_payment_status", columnList = "payment_status"),
        @Index(name = "idx_trade_no", columnList = "trade_no")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_no", unique = true, nullable = false, length = 64)
    private String orderNo;

    @Column(name = "user_id", nullable = false, length = 64)
    private String userId;

    @Column(name = "contract_no", nullable = false, length = 64)
    private String contractNo;

    @Column(name = "card_no_masked", nullable = false, length = 32)
    private String cardNoMasked;

    @Column(name = "bank_code", nullable = false, length = 20)
    private String bankCode;

    @Column(name = "order_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal orderAmount;

    @Column(name = "actual_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal actualAmount;

    @Column(name = "fee_amount", precision = 18, scale = 2)
    @Builder.Default
    private BigDecimal feeAmount = BigDecimal.ZERO;

    @Column(name = "payment_status", nullable = false, length = 20)
    @Builder.Default
    private String paymentStatus = "INIT";

    @Column(name = "refund_status", nullable = false, length = 20)
    @Builder.Default
    private String refundStatus = "NONE";

    @Column(name = "trade_no", length = 64)
    private String tradeNo;

    @Column(name = "channel", nullable = false, length = 20)
    private String channel;

    @Column(name = "order_desc", length = 500)
    private String orderDesc;

    @Column(name = "client_ip", length = 50)
    private String clientIp;

    @Column(name = "device_info", length = 500)
    private String deviceInfo;

    @Column(name = "risk_level", length = 20)
    @Builder.Default
    private String riskLevel = "LOW";

    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;

    @Column(name = "pay_time")
    private LocalDateTime payTime;

    @Column(name = "complete_time")
    private LocalDateTime completeTime;

    @Column(name = "timeout_time")
    private LocalDateTime timeoutTime;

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