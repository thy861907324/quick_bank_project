from api.base_api import BaseAPI


class PaymentAPI(BaseAPI):
    def __init__(self):
        super().__init__()
        self.base_path = "/api/v1/payment"
    
    def pay(self, order_no, user_id, contract_no, order_amount, order_desc=None, 
            channel="UNIONPAY", sms_code=None, async_mode=False):
        endpoint = f"{self.base_path}/pay"
        data = {
            "orderNo": order_no,
            "userId": user_id,
            "contractNo": contract_no,
            "orderAmount": order_amount,
            "orderDesc": order_desc,
            "channel": channel,
            "smsCode": sms_code,
            "asyncMode": async_mode
        }
        return self.post(endpoint, data)
    
    def pay_with_empty_order_no(self):
        endpoint = f"{self.base_path}/pay"
        data = {
            "orderNo": "",
            "userId": "U2024001",
            "contractNo": "CTR20240001",
            "orderAmount": 100.00
        }
        return self.post(endpoint, data)
    
    def pay_with_zero_amount(self):
        endpoint = f"{self.base_path}/pay"
        data = {
            "orderNo": "ORD20240001",
            "userId": "U2024001",
            "contractNo": "CTR20240001",
            "orderAmount": 0.00
        }
        return self.post(endpoint, data)
    
    def pay_with_min_amount(self):
        endpoint = f"{self.base_path}/pay"
        data = {
            "orderNo": "ORD20240001",
            "userId": "U2024001",
            "contractNo": "CTR20240001",
            "orderAmount": 0.01
        }
        return self.post(endpoint, data)
    
    def pay_with_invalid_contract(self):
        endpoint = f"{self.base_path}/pay"
        data = {
            "orderNo": "ORD20240001",
            "userId": "U2024001",
            "contractNo": "CTR_INVALID",
            "orderAmount": 100.00
        }
        return self.post(endpoint, data)
    
    def pay_with_over_limit(self):
        endpoint = f"{self.base_path}/pay"
        data = {
            "orderNo": "ORD20240001",
            "userId": "U2024001",
            "contractNo": "CTR20240001",
            "orderAmount": 1000000.00
        }
        return self.post(endpoint, data)
    
    def pay_async_mode(self):
        endpoint = f"{self.base_path}/pay"
        data = {
            "orderNo": "ORD20240001",
            "userId": "U2024001",
            "contractNo": "CTR20240001",
            "orderAmount": 200.00,
            "asyncMode": True
        }
        return self.post(endpoint, data)