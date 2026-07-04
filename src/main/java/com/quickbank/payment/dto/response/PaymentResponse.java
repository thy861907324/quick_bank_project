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
public class PaymentResponse {

    @Builder.Default
    private String code = "0000";

    @Builder.Default
    private String message = "支付成功";

    private String orderNo;

    private String transactionNo;

    private String tradeNo;

    private BigDecimal orderAmount;

    private BigDecimal actualAmount;

    private BigDecimal feeAmount;

    private String paymentStatus;

    private String cardNoMasked;

    private String bankCode;

    private LocalDateTime payTime;

    private String sign;

    public static PaymentResponse success(String orderNo, String transactionNo, String tradeNo,
                                          BigDecimal orderAmount, BigDecimal actualAmount, BigDecimal feeAmount,
                                          String paymentStatus, String cardNoMasked, String bankCode,
                                          LocalDateTime payTime, String sign) {
        return PaymentResponse.builder()
                .code("0000")
                .message("支付成功")
                .orderNo(orderNo)
                .transactionNo(transactionNo)
                .tradeNo(tradeNo)
                .orderAmount(orderAmount)
                .actualAmount(actualAmount)
                .feeAmount(feeAmount)
                .paymentStatus(paymentStatus)
                .cardNoMasked(cardNoMasked)
                .bankCode(bankCode)
                .payTime(payTime)
                .sign(sign)
                .build();
    }

    public static PaymentResponse pending(String orderNo, String transactionNo, String tradeNo,
                                          BigDecimal orderAmount) {
        return PaymentResponse.builder()
                .code("0001")
                .message("支付处理中")
                .orderNo(orderNo)
                .transactionNo(transactionNo)
                .tradeNo(tradeNo)
                .orderAmount(orderAmount)
                .paymentStatus("PROCESSING")
                .build();
    }

    public static PaymentResponse error(String code, String message) {
        return PaymentResponse.builder()
                .code(code)
                .message(message)
                .build();
    }
}