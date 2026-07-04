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
public class RefundResponse {

    @Builder.Default
    private String code = "0000";

    @Builder.Default
    private String message = "退款申请成功";

    private String refundNo;

    private String orderNo;

    private String transactionNo;

    private BigDecimal refundAmount;

    private BigDecimal originalAmount;

    private String refundStatus;

    private String auditStatus;

    private LocalDateTime expectedArrivalTime;

    private String sign;

    public static RefundResponse success(String refundNo, String orderNo, String transactionNo,
                                        BigDecimal refundAmount, BigDecimal originalAmount,
                                        String refundStatus, String auditStatus,
                                        LocalDateTime expectedArrivalTime, String sign) {
        return RefundResponse.builder()
                .code("0000")
                .message("退款申请成功")
                .refundNo(refundNo)
                .orderNo(orderNo)
                .transactionNo(transactionNo)
                .refundAmount(refundAmount)
                .originalAmount(originalAmount)
                .refundStatus(refundStatus)
                .auditStatus(auditStatus)
                .expectedArrivalTime(expectedArrivalTime)
                .sign(sign)
                .build();
    }

    public static RefundResponse error(String code, String message) {
        return RefundResponse.builder()
                .code(code)
                .message(message)
                .build();
    }
}