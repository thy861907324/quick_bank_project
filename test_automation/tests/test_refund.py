import pytest
try:
    import allure
    HAS_ALLURE = True
except ImportError:
    HAS_ALLURE = False

from api.refund_api import RefundAPI


class TestRefund:
    
    @pytest.fixture(autouse=True)
    def setup(self):
        self.refund_api = RefundAPI()
        yield
        self.refund_api.close()
    
    @pytest.mark.refund
    @pytest.mark.smoke
    def test_apply_refund_success(self):
        response = self.refund_api.apply_refund(
            order_no="ORD20240001",
            refund_no="RFD20240001",
            user_id="U2024001",
            refund_amount=100.00,
            refund_reason="用户申请退款",
            channel="UNIONPAY"
        )
        assert response.status_code == 200
        data = response.json()
        assert data["code"] == "0000"
        assert data["message"] == "退款申请成功"
        assert "refundStatus" in data
        assert "auditStatus" in data
    
    @pytest.mark.refund
    @pytest.mark.regression
    def test_apply_partial_refund(self):
        response = self.refund_api.apply_partial_refund()
        assert response.status_code == 200
        data = response.json()
        assert data["code"] == "0000"
        assert data["message"] == "退款申请成功"
    
    @pytest.mark.refund
    @pytest.mark.regression
    def test_apply_refund_with_invalid_order(self):
        response = self.refund_api.apply_refund_with_invalid_order()
        assert response.status_code == 400
        data = response.json()
        assert data["code"] == "4003"
        assert "订单不存在" in data["message"]
    
    @pytest.mark.refund
    @pytest.mark.regression
    def test_apply_refund_with_over_amount(self):
        response = self.refund_api.apply_refund_with_over_amount()
        assert response.status_code == 400
        data = response.json()
        assert data["code"] == "4010"
        assert "退款金额错误" in data["message"]
    
    @pytest.mark.refund
    @pytest.mark.regression
    def test_apply_refund_with_zero_amount(self):
        response = self.refund_api.apply_refund_with_zero_amount()
        assert response.status_code == 400
        data = response.json()
        assert data["code"] == "4001"
        assert "退款金额不能小于0.01" in data["message"]
    
    @pytest.mark.refund
    @pytest.mark.regression
    def test_apply_refund_with_empty_refund_no(self):
        response = self.refund_api.apply_refund_with_empty_refund_no()
        assert response.status_code == 400
        data = response.json()
        assert data["code"] == "4001"
        assert "参数校验失败" in data["message"]