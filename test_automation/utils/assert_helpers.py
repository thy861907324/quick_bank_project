"""断言工具库：业务断言、错误码校验、字段校验、响应耗时校验"""
from loguru import logger
from constants.error_codes import ErrorCode
from constants.response_fields import ResponseField


def assert_api_success(response, msg=""):
    """断言接口返回业务成功（HTTP 200 + code=0000）"""
    assert response.status_code == 200, f"HTTP状态码错误: {response.status_code} {msg}"
    body = response.json()
    assert body[ResponseField.CODE] == ErrorCode.SUCCESS, \
        f"业务码错误: 期望{ErrorCode.SUCCESS}, 实际{body[ResponseField.CODE]}, msg={body[ResponseField.MESSAGE]}"
    logger.info(f"断言成功: {msg}")
    return body


def assert_error_code(response, expected_code, msg=""):
    """断言接口返回指定错误码"""
    body = response.json()
    actual_code = body.get(ResponseField.CODE)
    assert actual_code == expected_code, \
        f"错误码不匹配: 期望{expected_code}, 实际{actual_code} {msg}"
    logger.info(f"断言成功（异常码）: expected={expected_code} {msg}")


def assert_message_contains(response, expected_text, msg=""):
    """断言响应 message 包含指定文本"""
    body = response.json()
    actual_msg = body.get(ResponseField.MESSAGE, "")
    assert expected_text in actual_msg, \
        f"message不匹配: 期望包含'{expected_text}', 实际'{actual_msg}' {msg}"


def assert_field_present(response, field_name, msg=""):
    """断言响应中包含指定字段"""
    body = response.json()
    assert field_name in body, f"字段{field_name}不存在 {msg}"


def assert_field_value(response, field_path: str, expected, msg=""):
    """断言嵌套字段值，field_path 用点号分隔，如 data.order.amount"""
    body = response.json()
    actual = body
    for key in field_path.split("."):
        assert key in actual, f"字段路径{field_path}中{key}不存在 {msg}"
        actual = actual[key]
    assert actual == expected, \
        f"字段{field_path}期望{expected}, 实际{actual} {msg}"


def assert_status_code(response, expected_code, msg=""):
    """断言 HTTP 状态码"""
    assert response.status_code == expected_code, \
        f"HTTP状态码: 期望{expected_code}, 实际{response.status_code} {msg}"


def assert_expected(response, expected: dict, msg=""):
    """根据 YAML expected 配置统一断言

    Args:
        response: requests.Response
        expected: dict，含 status_code/code/message/message_contains/fields_present/field_values
    """
    # HTTP 状态码
    if "status_code" in expected:
        assert_status_code(response, expected["status_code"], msg)

    body = response.json() if response.text else {}

    # 业务码
    if "code" in expected:
        actual_code = body.get(ResponseField.CODE)
        assert actual_code == expected["code"], \
            f"业务码: 期望{expected['code']}, 实际{actual_code} {msg}"

    # message 精确匹配
    if "message" in expected:
        actual_msg = body.get(ResponseField.MESSAGE, "")
        assert actual_msg == expected["message"], \
            f"message: 期望'{expected['message']}', 实际'{actual_msg}' {msg}"

    # message 包含匹配
    if "message_contains" in expected:
        actual_msg = body.get(ResponseField.MESSAGE, "")
        assert expected["message_contains"] in actual_msg, \
            f"message: 期望包含'{expected['message_contains']}', 实际'{actual_msg}' {msg}"

    # 字段存在性校验
    if "fields_present" in expected:
        for field in expected["fields_present"]:
            assert field in body, f"字段{field}不存在 {msg}"

    # 字段值校验
    if "field_values" in expected:
        for field_path, expected_val in expected["field_values"].items():
            actual = body
            for key in field_path.split("."):
                assert key in actual, f"字段路径{field_path}中{key}不存在 {msg}"
                actual = actual[key]
            assert actual == expected_val, \
                f"字段{field_path}: 期望{expected_val}, 实际{actual} {msg}"

    logger.info(f"断言通过: {msg}")
