package com.quickbank.payment.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContractSignResponse {

    @Builder.Default
    private String code = "0000";

    @Builder.Default
    private String message = "签约成功";

    private String contractNo;

    private String cardNoMasked;

    private String bankCode;

    private String bankName;

    private String cardType;

    private LocalDateTime contractTime;

    private LocalDateTime expireTime;

    private String sign;

    public static ContractSignResponse success(String contractNo, String cardNoMasked, String bankCode, 
                                               String bankName, String cardType, LocalDateTime contractTime, 
                                               LocalDateTime expireTime, String sign) {
        return ContractSignResponse.builder()
                .code("0000")
                .message("签约成功")
                .contractNo(contractNo)
                .cardNoMasked(cardNoMasked)
                .bankCode(bankCode)
                .bankName(bankName)
                .cardType(cardType)
                .contractTime(contractTime)
                .expireTime(expireTime)
                .sign(sign)
                .build();
    }

    public static ContractSignResponse error(String code, String message) {
        return ContractSignResponse.builder()
                .code(code)
                .message(message)
                .build();
    }
}