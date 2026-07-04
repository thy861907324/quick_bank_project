import pytest
import sys
import os

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))


@pytest.fixture(scope="session")
def base_url():
    from config.config import config
    return config.base_url


@pytest.fixture(scope="session")
def api_timeout():
    from config.config import config
    return config.TIMEOUT


@pytest.hookimpl(tryfirst=True)
def pytest_configure(config):
    config.addinivalue_line(
        "markers", "contract: 签约模块测试"
    )
    config.addinivalue_line(
        "markers", "payment: 支付模块测试"
    )
    config.addinivalue_line(
        "markers", "refund: 退款模块测试"
    )
    config.addinivalue_line(
        "markers", "order: 订单查询模块测试"
    )
    config.addinivalue_line(
        "markers", "smoke: 冒烟测试"
    )
    config.addinivalue_line(
        "markers", "regression: 回归测试"
    )


@pytest.fixture(scope="function")
def log_test_name(request):
    test_name = request.node.name
    print(f"\n{'='*60}")
    print(f"测试用例: {test_name}")
    print(f"{'='*60}")
    yield test_name
    print(f"\n{'='*60}")
    print(f"测试用例结束: {test_name}")
    print(f"{'='*60}")