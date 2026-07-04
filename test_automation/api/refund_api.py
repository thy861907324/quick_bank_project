from api.base_api import BaseAPI


class RefundAPI(BaseAPI):
    def __init__(self):
        super().__init__()
        self.base_path = "/api/v1/refund"
    
    def apply_refund(self, order_no, refund_no, user_id, refund_amount, 
                     refund_reason="用户申请退款", channel="UNIONPAY", partial_refund=False):
        endpoint = f"{self.base_path}/apply"
        data = {
            "orderNo": order_no,
            "refundNo": refund_no,
            "userId": user_id,
            "refundAmount": refund_amount,
            "refundReason": refund_reason,
            "channel": channel,
            "partialRefund": partial_refund
        }
        return self.post(endpoint, data)
    
    def apply_refund_with_invalid_order(self):
        endpoint = f"{self.base_path}/apply"
        data = {
            "orderNo": "ORD_INVALID",
            "refundNo": "RFD20240001",
            "userId": "U2024001",
            "refundAmount": 100.00
        }
        return self.post(endpoint, data)
    
    def apply_refund_with_over_amount(self):
        endpoint = f"{self.base_path}/apply"
        data = {
            "orderNo": "ORD20240001",
            "refundNo": "RFD20240001",
            "userId": "U2024001",
            "refundAmount": 200.00
        }
        return self.post(endpoint, data)
    
    def apply_partial_refund(self):
        endpoint = f"{self.base_path}/apply"
        data = {
            "orderNo": "ORD20240001",
            "refundNo": "RFD20240001",
            "userId": "U2024001",
            "refundAmount": 50.00,
            "partialRefund": True
        }
        return self.post(endpoint, data)
    
    def apply_refund_with_zero_amount(self):
        endpoint = f"{self.base_path}/apply"
        data = {
            "orderNo": "ORD20240001",
            "refundNo": "RFD20240001",
            "userId": "U2024001",
            "refundAmount": 0.00
        }
        return self.post(endpoint, data)
    
    def apply_refund_with_empty_refund_no(self):
        endpoint = f"{self.base_path}/apply"
        data = {
            "orderNo": "ORD20240001",
            "refundNo": "",
            "userId": "U2024001",
            "refundAmount": 100.00
        }
        return self.post(endpoint, data)