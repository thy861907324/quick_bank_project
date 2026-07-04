"""接口路径常量，与后端 Controller 对齐，消除魔法字符串"""


class Endpoint:
    # 签约模块
    CONTRACT_SIGN = "/api/v1/contract/sign"

    # 支付模块
    PAYMENT_PAY = "/api/v1/payment/pay"

    # 退款模块
    REFUND_APPLY = "/api/v1/refund/apply"

    # 订单查询模块
    ORDER_QUERY = "/api/v1/order/query"

    # 健康检查
    HEALTH_CHECK = "/actuator/health"
