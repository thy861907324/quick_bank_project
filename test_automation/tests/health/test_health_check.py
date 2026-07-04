"""健康检查模块测试"""
import pytest
from utils.assert_helpers import assert_api_success, assert_field_value


@pytest.mark.smoke
def test_health_check(health_api):
    """健康检查：验证服务可用性"""
    response = health_api.check()
    body = assert_api_success(response, msg="健康检查")
    assert_field_value(response, "data.status", "UP", msg="服务状态")
    assert_field_value(response, "data.service", "quick-bank-payment", msg="服务名称")
