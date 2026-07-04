package com.quickbank.payment.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderQueryRequest {

    @Size(max = 64, message = "订单号长度不能超过64位")
    private String orderNo;

    @Size(max = 64, message = "交易流水号长度不能超过64位")
    private String transactionNo;

    @Size(max = 64, message = "用户ID长度不能超过64位")
    private String userId;

    @Size(max = 64, message = "签约号长度不能超过64位")
    private String contractNo;

    @NotBlank(message = "请求唯一ID不能为空")
    @Size(max = 64, message = "请求唯一ID长度不能超过64位")
    private String requestId;

    @NotBlank(message = "签名不能为空")
    private String sign;
}