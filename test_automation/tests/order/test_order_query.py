"""订单查询模块测试（数据驱动）"""
import pytest
from utils.data_loader import load_yaml_cases
from utils.assert_helpers import assert_expected

cases = load_yaml_cases("data/yaml/order/order_cases.yaml")


@pytest.mark.order
@pytest.mark.parametrize("case", cases, ids=[c["case_id"] for c in cases])
def test_order_query(case, order_api):
    """订单查询接口测试：参数化用例来自 data/yaml/order/order_cases.yaml"""
    response = order_api.query(case["request"])
    assert_expected(response, case["expected"], msg=case["description"])
