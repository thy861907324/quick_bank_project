"""pytest 全局配置：通用 fixtures、marker 注册、动态标记、报告增强"""
import sys
import os
import pytest

# 将 test_automation 根目录加入 sys.path
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from utils.logger import setup_logger, get_logger
from config.config import config
from api.contract_api import ContractAPI
from api.payment_api import PaymentAPI
from api.refund_api import RefundAPI
from api.order_api import OrderAPI
from api.health_api import HealthAPI


# ========== Marker 注册 ==========
def pytest_configure(config):
    markers = [
        "contract: 签约模块测试",
        "payment: 支付模块测试",
        "refund: 退款模块测试",
        "order: 订单查询模块测试",
        "smoke: 冒烟测试（CI 必跑）",
        "regression: 回归测试",
    ]
    for m in markers:
        config.addinivalue_line("markers", m)


# ========== 会话级：初始化日志 ==========
@pytest.fixture(scope="session", autouse=True)
def init_logger():
    """会话开始时初始化结构化日志系统"""
    setup_logger(config.logging)
    logger = get_logger()
    logger.info(f"测试环境: {config.env} | base_url={config.base_url}")
    yield
    logger.info("测试会话结束")


# ========== 模块级：API 客户端 fixtures ==========
@pytest.fixture(scope="module")
def contract_api():
    api = ContractAPI()
    yield api
    api.close()


@pytest.fixture(scope="module")
def payment_api():
    api = PaymentAPI()
    yield api
    api.close()


@pytest.fixture(scope="module")
def refund_api():
    api = RefundAPI()
    yield api
    api.close()


@pytest.fixture(scope="module")
def order_api():
    api = OrderAPI()
    yield api
    api.close()


@pytest.fixture(scope="module")
def health_api():
    api = HealthAPI()
    yield api
    api.close()


# ========== 动态标记：从 YAML tags 自动添加 marker ==========
def pytest_collection_modifyitems(items):
    """根据参数化用例的 tags 字段动态添加 pytest marker"""
    tag_mapping = {
        "smoke": pytest.mark.smoke,
        "regression": pytest.mark.regression,
        "contract": pytest.mark.contract,
        "payment": pytest.mark.payment,
        "refund": pytest.mark.refund,
        "order": pytest.mark.order,
    }
    for item in items:
        # 从 callspec 获取参数化的 case 数据
        if hasattr(item, "callspec") and "case" in item.callspec.params:
            case = item.callspec.params["case"]
            tags = case.get("tags", [])
            for tag in tags:
                if tag in tag_mapping:
                    item.add_marker(tag_mapping[tag])


# ========== 报告增强：失败时附加上下文 ==========
@pytest.hookimpl(hookwrapper=True)
def pytest_runtest_makereport(item, call):
    """测试失败时记录额外上下文到日志"""
    outcome = yield
    report = outcome.get_result()
    if report.when == "call" and report.failed:
        logger = get_logger()
        logger.error(f"用例失败: {item.nodeid} | duration={report.duration:.2f}s")
