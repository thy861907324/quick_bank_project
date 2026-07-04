package com.quickbank.payment.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderQueryResponse {

    @Builder.Default
    private String code = "0000";

    @Builder.Default
    private String message = "查询成功";

    private OrderInfo orderInfo;

    private TransactionInfo transactionInfo;

    private RefundInfo refundInfo;

    private String sign;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrderInfo {
        private String orderNo;
        private String userId;
        private String contractNo;
        private String cardNoMasked;
        private String bankCode;
        private String bankName;
        private BigDecimal orderAmount;
        private BigDecimal actualAmount;
        private BigDecimal feeAmount;
        private String paymentStatus;
        private String refundStatus;
        private String tradeNo;
        private String channel;
        private String orderDesc;
        private LocalDateTime createTime;
        private LocalDateTime payTime;
        private LocalDateTime completeTime;
        private LocalDateTime timeoutTime;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TransactionInfo {
        private String transactionNo;
        private String transactionType;
        private String transactionStatus;
        private BigDecimal amount;
        private String channel;
        private String channelTransactionNo;
        private String responseCode;
        private String responseMessage;
        private String riskLevel;
        private LocalDateTime createTime;
        private LocalDateTime completeTime;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RefundInfo {
        private String refundNo;
        private BigDecimal refundAmount;
        private String refundStatus;
        private String auditStatus;
        private String refundReason;
        private LocalDateTime expectedArrivalTime;
        private LocalDateTime applyTime;
        private LocalDateTime completeTime;
    }

    public static OrderQueryResponse success(OrderInfo orderInfo, TransactionInfo transactionInfo, 
                                             RefundInfo refundInfo, String sign) {
        return OrderQueryResponse.builder()
                .code("0000")
                .message("查询成功")
                .orderInfo(orderInfo)
                .transactionInfo(transactionInfo)
                .refundInfo(refundInfo)
                .sign(sign)
                .build();
    }

    public static OrderQueryResponse error(String code, String message) {
        return OrderQueryResponse.builder()
                .code(code)
                .message(message)
                .build();
    }
}