package com.quickbank.payment.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContractSignRequest {

    @NotBlank(message = "用户ID不能为空")
    @Size(max = 64, message = "用户ID长度不能超过64位")
    private String userId;

    @NotBlank(message = "银行卡号不能为空")
    @Pattern(regexp = "^\\d{16,19}$", message = "银行卡号格式不正确")
    private String cardNo;

    @NotBlank(message = "持卡人姓名不能为空")
    @Size(max = 100, message = "持卡人姓名长度不能超过100位")
    private String cardholderName;

    @NotBlank(message = "身份证号不能为空")
    @Pattern(regexp = "^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[0-9Xx]$", message = "身份证号格式不正确")
    private String idCard;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String mobile;

    @NotBlank(message = "有效期不能为空")
    @Pattern(regexp = "^(0[1-9]|1[0-2])/\\d{2}$", message = "有效期格式不正确，应为MM/YY")
    private String expireDate;

    @NotBlank(message = "CVV2不能为空")
    @Pattern(regexp = "^\\d{3,4}$", message = "CVV2格式不正确")
    private String cvv2;

    @NotBlank(message = "短信验证码不能为空")
    @Pattern(regexp = "^\\d{6}$", message = "短信验证码格式不正确")
    private String smsCode;

    @Size(max = 500, message = "设备信息长度不能超过500位")
    private String deviceInfo;

    @NotBlank(message = "请求唯一ID不能为空")
    @Size(max = 64, message = "请求唯一ID长度不能超过64位")
    private String requestId;

    @NotBlank(message = "签名不能为空")
    private String sign;
}