"""支付模块测试（数据驱动）"""
import pytest
from utils.data_loader import load_yaml_cases
from utils.assert_helpers import assert_expected

cases = load_yaml_cases("data/yaml/payment/payment_cases.yaml")


@pytest.mark.payment
@pytest.mark.parametrize("case", cases, ids=[c["case_id"] for c in cases])
def test_payment_pay(case, payment_api):
    """支付接口测试：参数化用例来自 data/yaml/payment/payment_cases.yaml"""
    response = payment_api.pay(case["request"])
    assert_expected(response, case["expected"], msg=case["description"])
