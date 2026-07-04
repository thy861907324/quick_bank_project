"""支付模块 API 封装"""
from api.base_api import BaseAPI
from constants.endpoints import Endpoint


class PaymentAPI(BaseAPI):
    def pay(self, data: dict):
        """支付接口（数据驱动：接收完整请求体）

        Args:
            data: 支付请求参数字典
        """
        return self.post(Endpoint.PAYMENT_PAY, data)
