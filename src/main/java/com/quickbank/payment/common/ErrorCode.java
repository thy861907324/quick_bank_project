package com.quickbank.payment.common;

public enum ErrorCode {

    SUCCESS("0000", "成功"),
    
    PARAM_INVALID("4001", "参数校验失败"),
    DUPLICATE_REQUEST("4002", "重复请求"),
    ORDER_NOT_FOUND("4003", "订单不存在"),
    ORDER_STATUS_ERROR("4004", "订单状态错误"),
    CONTRACT_NOT_FOUND("4005", "签约信息不存在"),
    SIGNATURE_MISSING("4006", "请求签名不能为空"),
    SIGNATURE_VERIFY_FAILED("4007", "请求签名验证失败"),
    SIGNATURE_EXCEPTION("4008", "签名验证异常"),
    REQUEST_ID_MISSING("4009", "请求唯一ID不能为空"),
    REFUND_AMOUNT_ERROR("4010", "退款金额错误"),
    REFUND_NOT_ALLOWED("4011", "当前状态不允许退款"),
    REFUND_ALREADY_DONE("4012", "已完成退款"),
    BANK_CARD_INVALID("4013", "银行卡信息无效"),
    BALANCE_INSUFFICIENT("4014", "余额不足"),
    PAYMENT_LIMIT_EXCEEDED("4015", "支付金额超限"),
    
    RISK_CONTROL_BLOCKED("4101", "风控拦截"),
    
    UNIONPAY_ERROR("5001", "银联接口调用失败"),
    UNIONPAY_TIMEOUT("5002", "银联接口超时"),
    
    SYSTEM_ERROR("9999", "系统内部错误");

    private final String code;
    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}