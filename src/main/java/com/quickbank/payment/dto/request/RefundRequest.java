package com.quickbank.payment.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefundRequest {

    @NotBlank(message = "订单号不能为空")
    @Size(max = 64, message = "订单号长度不能超过64位")
    private String orderNo;

    @NotBlank(message = "退款申请单号不能为空")
    @Size(max = 64, message = "退款申请单号长度不能超过64位")
    private String refundNo;

    @NotBlank(message = "用户ID不能为空")
    @Size(max = 64, message = "用户ID长度不能超过64位")
    private String userId;

    @Size(max = 64, message = "商户ID长度不能超过64位")
    private String merchantId;

    @NotNull(message = "退款金额不能为空")
    @DecimalMin(value = "0.01", message = "退款金额不能小于0.01")
    private BigDecimal refundAmount;

    @Size(max = 500, message = "退款原因长度不能超过500位")
    @Builder.Default
    private String refundReason = "用户申请退款";

    @Size(max = 20, message = "渠道长度不能超过20位")
    @Builder.Default
    private String channel = "UNIONPAY";

    @NotBlank(message = "请求唯一ID不能为空")
    @Size(max = 64, message = "请求唯一ID长度不能超过64位")
    private String requestId;

    @NotBlank(message = "签名不能为空")
    private String sign;

    private Boolean partialRefund;
}