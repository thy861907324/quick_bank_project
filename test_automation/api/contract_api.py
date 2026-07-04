from api.base_api import BaseAPI


class ContractAPI(BaseAPI):
    def __init__(self):
        super().__init__()
        self.base_path = "/api/v1/contract"
    
    def sign_contract(self, user_id, card_no, cardholder_name, id_card, mobile, 
                      expire_date, cvv2, sms_code, device_info=None):
        endpoint = f"{self.base_path}/sign"
        data = {
            "userId": user_id,
            "cardNo": card_no,
            "cardholderName": cardholder_name,
            "idCard": id_card,
            "mobile": mobile,
            "expireDate": expire_date,
            "cvv2": cvv2,
            "smsCode": sms_code,
            "deviceInfo": device_info
        }
        return self.post(endpoint, data)
    
    def sign_contract_without_user_id(self):
        endpoint = f"{self.base_path}/sign"
        data = {
            "userId": "",
            "cardNo": "6222021234567890123",
            "cardholderName": "张三",
            "idCard": "110101199001011234",
            "mobile": "13800138000",
            "expireDate": "12/28",
            "cvv2": "123",
            "smsCode": "123456"
        }
        return self.post(endpoint, data)
    
    def sign_contract_with_invalid_card(self):
        endpoint = f"{self.base_path}/sign"
        data = {
            "userId": "U2024001",
            "cardNo": "123456",
            "cardholderName": "张三",
            "idCard": "110101199001011234",
            "mobile": "13800138000",
            "expireDate": "12/28",
            "cvv2": "123",
            "smsCode": "123456"
        }
        return self.post(endpoint, data)
    
    def sign_contract_with_invalid_id_card(self):
        endpoint = f"{self.base_path}/sign"
        data = {
            "userId": "U2024001",
            "cardNo": "6222021234567890123",
            "cardholderName": "张三",
            "idCard": "123456",
            "mobile": "13800138000",
            "expireDate": "12/28",
            "cvv2": "123",
            "smsCode": "123456"
        }
        return self.post(endpoint, data)
    
    def sign_contract_with_invalid_mobile(self):
        endpoint = f"{self.base_path}/sign"
        data = {
            "userId": "U2024001",
            "cardNo": "6222021234567890123",
            "cardholderName": "张三",
            "idCard": "110101199001011234",
            "mobile": "123456",
            "expireDate": "12/28",
            "cvv2": "123",
            "smsCode": "123456"
        }
        return self.post(endpoint, data)
    
    def sign_contract_without_sign(self):
        endpoint = f"{self.base_path}/sign"
        data = {
            "userId": "U2024001",
            "cardNo": "6222021234567890123",
            "cardholderName": "张三",
            "idCard": "110101199001011234",
            "mobile": "13800138000",
            "expireDate": "12/28",
            "cvv2": "123",
            "smsCode": "123456",
            "sign": ""
        }
        return self.post(endpoint, data)