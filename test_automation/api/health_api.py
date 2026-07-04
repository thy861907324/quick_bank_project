from api.base_api import BaseAPI


class HealthAPI(BaseAPI):
    def __init__(self):
        super().__init__()
    
    def health_check(self):
        endpoint = "/api/v1/health"
        return self.get(endpoint)