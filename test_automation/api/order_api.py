from api.base_api import BaseAPI


class OrderAPI(BaseAPI):
    def __init__(self):
        super().__init__()
        self.base_path = "/api/v1/order"
    
    def query_order(self, order_no=None, transaction_no=None, user_id=None, contract_no=None):
        endpoint = f"{self.base_path}/query"
        params = {
            "orderNo": order_no,
            "transactionNo": transaction_no,
            "userId": user_id,
            "contractNo": contract_no
        }
        return self.get(endpoint, params)
    
    def query_order_by_order_no(self, order_no):
        endpoint = f"{self.base_path}/query"
        params = {
            "orderNo": order_no
        }
        return self.get(endpoint, params)
    
    def query_order_by_transaction_no(self, transaction_no):
        endpoint = f"{self.base_path}/query"
        params = {
            "transactionNo": transaction_no
        }
        return self.get(endpoint, params)
    
    def query_order_by_user_id(self, user_id):
        endpoint = f"{self.base_path}/query"
        params = {
            "userId": user_id
        }
        return self.get(endpoint, params)
    
    def query_order_by_contract_no(self, contract_no):
        endpoint = f"{self.base_path}/query"
        params = {
            "contractNo": contract_no
        }
        return self.get(endpoint, params)
    
    def query_order_with_invalid_order_no(self):
        endpoint = f"{self.base_path}/query"
        params = {
            "orderNo": "ORD_INVALID"
        }
        return self.get(endpoint, params)
    
    def query_order_without_request_id(self):
        endpoint = f"{self.base_path}/query"
        params = {
            "orderNo": "ORD20240001",
            "requestId": "",
            "sign": "abc123"
        }
        return self.get(endpoint, params)