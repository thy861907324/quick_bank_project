"""业务错误码常量，与后端 ErrorCode.java 保持同步"""


class ErrorCode:
    SUCCESS = "0000"
    PARAM_INVALID = "4001"
    DUPLICATE_REQUEST = "4002"
    ORDER_NOT_FOUND = "4003"
    ORDER_STATUS_ERROR = "4004"
    CONTRACT_NOT_FOUND = "4005"
    SIGNATURE_MISSING = "4006"
    SIGNATURE_VERIFY_FAILED = "4007"
    SIGNATURE_EXCEPTION = "4008"
    REQUEST_ID_MISSING = "4009"
    REFUND_AMOUNT_ERROR = "4010"
    REFUND_NOT_ALLOWED = "4011"
    REFUND_ALREADY_DONE = "4012"
    BANK_CARD_INVALID = "4013"
    BALANCE_INSUFFICIENT = "4014"
    PAYMENT_LIMIT_EXCEEDED = "4015"
    RISK_CONTROL_BLOCKED = "4101"
    UNIONPAY_ERROR = "5001"
    UNIONPAY_TIMEOUT = "5002"
    SYSTEM_ERROR = "9999"


# 错误码 -> 提示信息映射（断言时用于校验 message）
ERROR_MESSAGES = {
    ErrorCode.SUCCESS: "成功",
    ErrorCode.PARAM_INVALID: "参数校验失败",
    ErrorCode.DUPLICATE_REQUEST: "重复请求",
    ErrorCode.ORDER_NOT_FOUND: "订单不存在",
    ErrorCode.ORDER_STATUS_ERROR: "订单状态错误",
    ErrorCode.CONTRACT_NOT_FOUND: "签约信息不存在",
    ErrorCode.SIGNATURE_MISSING: "请求签名不能为空",
    ErrorCode.SIGNATURE_VERIFY_FAILED: "请求签名验证失败",
    ErrorCode.SIGNATURE_EXCEPTION: "签名验证异常",
    ErrorCode.REQUEST_ID_MISSING: "请求唯一ID不能为空",
    ErrorCode.REFUND_AMOUNT_ERROR: "退款金额错误",
    ErrorCode.REFUND_NOT_ALLOWED: "当前状态不允许退款",
    ErrorCode.REFUND_ALREADY_DONE: "已完成退款",
    ErrorCode.BANK_CARD_INVALID: "银行卡信息无效",
    ErrorCode.BALANCE_INSUFFICIENT: "余额不足",
    ErrorCode.PAYMENT_LIMIT_EXCEEDED: "支付金额超限",
    ErrorCode.RISK_CONTROL_BLOCKED: "风控拦截",
    ErrorCode.UNIONPAY_ERROR: "银联接口调用失败",
    ErrorCode.UNIONPAY_TIMEOUT: "银联接口超时",
    ErrorCode.SYSTEM_ERROR: "系统内部错误",
}
