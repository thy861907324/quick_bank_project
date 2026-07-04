package com.quickbank.payment.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Entity
@Table(name = "operation_logs", indexes = {
        @Index(name = "idx_operator_id", columnList = "operator_id"),
        @Index(name = "idx_operation_type", columnList = "operation_type"),
        @Index(name = "idx_operation_time", columnList = "operation_time"),
        @Index(name = "idx_target_id", columnList = "target_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OperationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "log_no", unique = true, nullable = false, length = 64)
    private String logNo;

    @Column(name = "operator_id", nullable = false, length = 64)
    private String operatorId;

    @Column(name = "operator_name", length = 100)
    private String operatorName;

    @Column(name = "operation_type", nullable = false, length = 50)
    private String operationType;

    @Column(name = "operation_module", nullable = false, length = 50)
    private String operationModule;

    @Column(name = "operation_desc", nullable = false, length = 500)
    private String operationDesc;

    @Column(name = "target_id", length = 64)
    private String targetId;

    @Column(name = "target_type", length = 50)
    private String targetType;

    @Column(name = "request_data", columnDefinition = "TEXT")
    private String requestData;

    @Column(name = "response_data", columnDefinition = "TEXT")
    private String responseData;

    @Column(name = "client_ip", nullable = false, length = 50)
    private String clientIp;

    @Column(name = "device_info", length = 500)
    private String deviceInfo;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "operation_result", nullable = false, length = 20)
    @Builder.Default
    private String operationResult = "SUCCESS";

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "operation_time", nullable = false)
    private LocalDateTime operationTime;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (operationTime == null) {
            operationTime = LocalDateTime.now();
        }
    }
}