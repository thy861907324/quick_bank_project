package com.quickbank.payment.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "merchants", indexes = {
        @Index(name = "idx_merchant_id", columnList = "merchant_id"),
        @Index(name = "idx_merchant_name", columnList = "merchant_name"),
        @Index(name = "idx_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Merchant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "merchant_id", unique = true, nullable = false, length = 64)
    private String merchantId;

    @Column(name = "merchant_name", nullable = false, length = 200)
    private String merchantName;

    @Column(name = "merchant_short_name", length = 100)
    private String merchantShortName;

    @Column(name = "merchant_type", nullable = false, length = 20)
    private String merchantType;

    @Column(name = "business_license", length = 200)
    private String businessLicense;

    @Column(name = "contact_name", nullable = false, length = 100)
    private String contactName;

    @Column(name = "contact_phone", nullable = false, length = 20)
    private String contactPhone;

    @Column(name = "contact_email", length = 100)
    private String contactEmail;

    @Column(name = "notify_url", nullable = false, length = 500)
    private String notifyUrl;

    @Column(name = "sign_key", nullable = false, length = 256)
    private String signKey;

    @Column(name = "single_payment_limit", precision = 18, scale = 2)
    @Builder.Default
    private BigDecimal singlePaymentLimit = new BigDecimal("50000");

    @Column(name = "daily_payment_limit", precision = 18, scale = 2)
    @Builder.Default
    private BigDecimal dailyPaymentLimit = new BigDecimal("200000");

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
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}