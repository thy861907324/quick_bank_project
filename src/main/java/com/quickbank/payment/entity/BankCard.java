package com.quickbank.payment.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Entity
@Table(name = "bank_cards", indexes = {
        @Index(name = "idx_user_id", columnList = "user_id"),
        @Index(name = "idx_card_no", columnList = "card_no"),
        @Index(name = "idx_contract_no", columnList = "contract_no"),
        @Index(name = "idx_bank_code", columnList = "bank_code")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, length = 64)
    private String userId;

    @Column(name = "card_no", nullable = false, length = 32)
    private String cardNo;

    @Column(name = "card_no_masked", nullable = false, length = 32)
    private String cardNoMasked;

    @Column(name = "card_type", nullable = false, length = 20)
    private String cardType;

    @Column(name = "bank_code", nullable = false, length = 20)
    private String bankCode;

    @Column(name = "bank_name", nullable = false, length = 100)
    private String bankName;

    @Column(name = "cardholder_name", nullable = false, length = 100)
    private String cardholderName;

    @Column(name = "expire_date", nullable = false, length = 10)
    private String expireDate;

    @Column(name = "contract_no", unique = true, nullable = false, length = 64)
    private String contractNo;

    @Column(name = "contract_status", nullable = false, length = 20)
    @Builder.Default
    private String contractStatus = "ACTIVE";

    @Column(name = "contract_time", nullable = false)
    private LocalDateTime contractTime;

    @Column(name = "contract_expire_time")
    private LocalDateTime contractExpireTime;

    @Column(name = "is_default", nullable = false)
    @Builder.Default
    private Boolean isDefault = false;

    @Column(name = "cvv2_hash", nullable = false, length = 256)
    private String cvv2Hash;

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
        if (contractTime == null) {
            contractTime = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}