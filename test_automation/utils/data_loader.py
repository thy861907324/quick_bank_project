"""YAML/JSON 数据加载器，支持缓存"""
import json
from pathlib import Path
import yaml

_cache = {}


def load_yaml(file_path: str) -> list:
    """加载 YAML 测试数据文件，带缓存

    Args:
        file_path: 相对于 test_automation 根目录的路径

    Returns:
        用例数据列表
    """
    abs_path = Path(file_path)
    if not abs_path.is_absolute():
        abs_path = Path(__file__).parent.parent / file_path

    if str(abs_path) in _cache:
        return _cache[str(abs_path)]

    with open(abs_path, "r", encoding="utf-8") as f:
        data = yaml.safe_load(f)

    _cache[str(abs_path)] = data
    return data


def load_json(file_path: str):
    """加载 JSON 文件"""
    abs_path = Path(file_path)
    if not abs_path.is_absolute():
        abs_path = Path(__file__).parent.parent / file_path

    if str(abs_path) in _cache:
        return _cache[str(abs_path)]

    with open(abs_path, "r", encoding="utf-8") as f:
        data = json.load(f)

    _cache[str(abs_path)] = data
    return data


def load_yaml_cases(file_path: str) -> list:
    """加载 YAML 测试用例，用于 pytest.mark.parametrize

    Returns:
        用例列表，每条含 case_id/description/request/expected
    """
    return load_yaml(file_path)
