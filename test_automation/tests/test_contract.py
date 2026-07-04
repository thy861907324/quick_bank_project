import pytest
try:
    import allure
    HAS_ALLURE = True
except ImportError:
    HAS_ALLURE = False

from api.contract_api import ContractAPI


class TestContract:
    
    @pytest.fixture(autouse=True)
    def setup(self):
        self.contract_api = ContractAPI()
        yield
        self.contract_api.close()
    
    @pytest.mark.contract
    @pytest.mark.smoke
    def test_sign_contract_success(self):
        response = self.contract_api.sign_contract(
            user_id="U2024001",
            card_no="6222021234567890123",
            cardholder_name="张三",
            id_card="110101199001011234",
            mobile="13800138000",
            expire_date="12/28",
            cvv2="123",
            sms_code="123456"
        )
        assert response.status_code == 200
        data = response.json()
        assert data["code"] == "0000"
        assert data["message"] == "签约成功"
        assert "contractNo" in data
        assert "cardNoMasked" in data
    
    @pytest.mark.contract
    @pytest.mark.regression
    def test_sign_contract_without_user_id(self):
        response = self.contract_api.sign_contract_without_user_id()
        assert response.status_code == 400
        data = response.json()
        assert data["code"] == "4001"
        assert "参数校验失败" in data["message"]
    
    @pytest.mark.contract
    @pytest.mark.regression
    def test_sign_contract_with_invalid_card(self):
        response = self.contract_api.sign_contract_with_invalid_card()
        assert response.status_code == 400
        data = response.json()
        assert data["code"] == "4001"
        assert "银行卡号格式不正确" in data["message"]
    
    @pytest.mark.contract
    @pytest.mark.regression
    def test_sign_contract_with_invalid_id_card(self):
        response = self.contract_api.sign_contract_with_invalid_id_card()
        assert response.status_code == 400
        data = response.json()
        assert data["code"] == "4001"
        assert "身份证号格式不正确" in data["message"]
    
    @pytest.mark.contract
    @pytest.mark.regression
    def test_sign_contract_with_invalid_mobile(self):
        response = self.contract_api.sign_contract_with_invalid_mobile()
        assert response.status_code == 400
        data = response.json()
        assert data["code"] == "4001"
        assert "手机号格式不正确" in data["message"]
    
    @pytest.mark.contract
    @pytest.mark.regression
    def test_sign_contract_without_sign(self):
        response = self.contract_api.sign_contract_without_sign()
        assert response.status_code == 400
        data = response.json()
        assert data["code"] == "4006"
        assert "请求签名不能为空" in data["message"]