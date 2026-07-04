"""退款模块 API 封装"""
from api.base_api import BaseAPI
from constants.endpoints import Endpoint


class RefundAPI(BaseAPI):
    def apply(self, data: dict):
        """退款接口（数据驱动：接收完整请求体）

        Args:
            data: 退款请求参数字典
        """
        return self.post(Endpoint.REFUND_APPLY, data)
