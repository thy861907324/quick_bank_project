package com.quickbank.payment.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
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
public class PaymentRequest {

    @NotBlank(message = "订单号不能为空")
    @Size(max = 64, message = "订单号长度不能超过64位")
    private String orderNo;

    @NotBlank(message = "用户ID不能为空")
    @Size(max = 64, message = "用户ID长度不能超过64位")
    private String userId;

    @NotBlank(message = "签约号不能为空")
    @Size(max = 64, message = "签约号长度不能超过64位")
    private String contractNo;

    @NotNull(message = "订单金额不能为空")
    @DecimalMin(value = "0.01", message = "订单金额不能小于0.01")
    private BigDecimal orderAmount;

    @Size(max = 500, message = "订单描述长度不能超过500位")
    private String orderDesc;

    @Size(max = 20, message = "渠道长度不能超过20位")
    @Builder.Default
    private String channel = "UNIONPAY";

    @Size(max = 50, message = "客户端IP长度不能超过50位")
    private String clientIp;

    @Size(max = 500, message = "设备信息长度不能超过500位")
    private String deviceInfo;

    @Pattern(regexp = "^\\d{6}$", message = "交易密码格式不正确")
    private String transactionPassword;

    @Pattern(regexp = "^\\d{6}$", message = "短信验证码格式不正确")
    private String smsCode;

    @NotBlank(message = "请求唯一ID不能为空")
    @Size(max = 64, message = "请求唯一ID长度不能超过64位")
    private String requestId;

    @NotBlank(message = "签名不能为空")
    private String sign;

    private Boolean asyncMode;
}