"""签约模块测试（数据驱动）"""
import pytest
from utils.data_loader import load_yaml_cases
from utils.assert_helpers import assert_expected

cases = load_yaml_cases("data/yaml/contract/contract_cases.yaml")


@pytest.mark.contract
@pytest.mark.parametrize("case", cases, ids=[c["case_id"] for c in cases])
def test_contract_sign(case, contract_api):
    """签约接口测试：参数化用例来自 data/yaml/contract/contract_cases.yaml"""
    response = contract_api.sign(case["request"])
    assert_expected(response, case["expected"], msg=case["description"])
