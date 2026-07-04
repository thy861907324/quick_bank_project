import pytest
try:
    import allure
    HAS_ALLURE = True
except ImportError:
    HAS_ALLURE = False

from api.order_api import OrderAPI


class TestOrderQuery:
    
    @pytest.fixture(autouse=True)
    def setup(self):
        self.order_api = OrderAPI()
        yield
        self.order_api.close()
    
    @pytest.mark.order
    @pytest.mark.smoke
    def test_query_order_by_order_no(self):
        response = self.order_api.query_order_by_order_no("ORD20240001")
        assert response.status_code == 200
        data = response.json()
        assert data["code"] == "0000"
        assert data["message"] == "查询成功"
        assert "orderInfo" in data
    
    @pytest.mark.order
    @pytest.mark.regression
    def test_query_order_by_transaction_no(self):
        response = self.order_api.query_order_by_transaction_no("TRX20240001")
        assert response.status_code == 200
        data = response.json()
        assert data["code"] == "0000"
        assert data["message"] == "查询成功"
    
    @pytest.mark.order
    @pytest.mark.regression
    def test_query_order_by_user_id(self):
        response = self.order_api.query_order_by_user_id("U2024001")
        assert response.status_code == 200
        data = response.json()
        assert data["code"] == "0000"
        assert data["message"] == "查询成功"
    
    @pytest.mark.order
    @pytest.mark.regression
    def test_query_order_by_contract_no(self):
        response = self.order_api.query_order_by_contract_no("CTR20240001")
        assert response.status_code == 200
        data = response.json()
        assert data["code"] == "0000"
        assert data["message"] == "查询成功"
    
    @pytest.mark.order
    @pytest.mark.regression
    def test_query_order_with_invalid_order_no(self):
        response = self.order_api.query_order_with_invalid_order_no()
        assert response.status_code == 400
        data = response.json()
        assert data["code"] == "4003"
        assert "订单不存在" in data["message"]