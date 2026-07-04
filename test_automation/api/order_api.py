"""订单查询模块 API 封装"""
from api.base_api import BaseAPI
from constants.endpoints import Endpoint


class OrderAPI(BaseAPI):
    def query(self, params: dict):
        """订单查询接口（数据驱动：接收完整查询参数）

        Args:
            params: 查询参数字典
        """
        return self.get(Endpoint.ORDER_QUERY, params)
