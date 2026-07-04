import pytest
try:
    import allure
    HAS_ALLURE = True
except ImportError:
    HAS_ALLURE = False

from api.health_api import HealthAPI


class TestHealth:
    
    @pytest.fixture(autouse=True)
    def setup(self):
        self.health_api = HealthAPI()
        yield
        self.health_api.close()
    
    @pytest.mark.smoke
    def test_health_check(self):
        response = self.health_api.health_check()
        assert response.status_code == 200
        data = response.json()
        assert data["code"] == "0000"
        assert data["data"]["status"] == "UP"
        assert data["data"]["service"] == "quick-bank-payment"