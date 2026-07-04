import pytest
try:
    import allure
    HAS_ALLURE = True
except ImportError:
    HAS_ALLURE = False

from api.payment_api import PaymentAPI


class TestPayment:
    
    @pytest.fixture(autouse=True)
    def setup(self):
        self.payment_api = PaymentAPI()
        yield
        self.payment_api.close()
    
    @pytest.mark.payment
    @pytest.mark.smoke
    def test_pay_success(self):
        response = self.payment_api.pay(
            order_no="ORD20240001",
            user_id="U2024001",
            contract_no="CTR20240001",
            order_amount=100.00,
            order_desc="测试订单",
            channel="UNIONPAY",
            sms_code="123456"
        )
        assert response.status_code == 200
        data = response.json()
        assert data["code"] == "0000"
        assert data["message"] == "支付成功"
        assert "transactionNo" in data
        assert "tradeNo" in data
        assert data["paymentStatus"] == "SUCCESS"
    
    @pytest.mark.payment
    @pytest.mark.regression
    def test_pay_async_mode(self):
        response = self.payment_api.pay_async_mode()
        assert response.status_code == 202
        data = response.json()
        assert data["code"] == "0001"
        assert data["message"] == "支付处理中"
        assert data["paymentStatus"] == "PROCESSING"
    
    @pytest.mark.payment
    @pytest.mark.regression
    def test_pay_with_empty_order_no(self):
        response = self.payment_api.pay_with_empty_order_no()
        assert response.status_code == 400
        data = response.json()
        assert data["code"] == "4001"
        assert "参数校验失败" in data["message"]
    
    @pytest.mark.payment
    @pytest.mark.regression
    def test_pay_with_zero_amount(self):
        response = self.payment_api.pay_with_zero_amount()
        assert response.status_code == 400
        data = response.json()
        assert data["code"] == "4001"
        assert "订单金额不能小于0.01" in data["message"]
    
    @pytest.mark.payment
    @pytest.mark.regression
    def test_pay_with_min_amount(self):
        response = self.payment_api.pay_with_min_amount()
        assert response.status_code == 200
        data = response.json()
        assert data["code"] == "0000"
        assert data["message"] == "支付成功"
    
    @pytest.mark.payment
    @pytest.mark.regression
    def test_pay_with_invalid_contract(self):
        response = self.payment_api.pay_with_invalid_contract()
        assert response.status_code == 400
        data = response.json()
        assert data["code"] == "4005"
        assert "签约信息不存在" in data["message"]
    
    @pytest.mark.payment
    @pytest.mark.regression
    def test_pay_with_over_limit(self):
        response = self.payment_api.pay_with_over_limit()
        assert response.status_code == 400
        data = response.json()
        assert data["code"] == "4015"
        assert "支付金额超限" in data["message"]