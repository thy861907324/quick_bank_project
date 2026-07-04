"""健康检查 API 封装"""
from api.base_api import BaseAPI
from constants.endpoints import Endpoint


class HealthAPI(BaseAPI):
    def check(self):
        """健康检查接口"""
        return self.get(Endpoint.HEALTH_CHECK)
