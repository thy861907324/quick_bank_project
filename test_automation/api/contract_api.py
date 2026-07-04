"""签约模块 API 封装"""
from api.base_api import BaseAPI
from constants.endpoints import Endpoint


class ContractAPI(BaseAPI):
    def sign(self, data: dict):
        """签约接口（数据驱动：接收完整请求体）

        Args:
            data: 签约请求参数字典
        """
        return self.post(Endpoint.CONTRACT_SIGN, data)
