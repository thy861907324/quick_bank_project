"""退款模块测试（数据驱动）"""
import pytest
from utils.data_loader import load_yaml_cases
from utils.assert_helpers import assert_expected

cases = load_yaml_cases("data/yaml/refund/refund_cases.yaml")


@pytest.mark.refund
@pytest.mark.parametrize("case", cases, ids=[c["case_id"] for c in cases])
def test_refund_apply(case, refund_api):
    """退款接口测试：参数化用例来自 data/yaml/refund/refund_cases.yaml"""
    response = refund_api.apply(case["request"])
    assert_expected(response, case["expected"], msg=case["description"])
