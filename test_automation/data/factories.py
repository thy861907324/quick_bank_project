"""数据工厂：动态生成随机测试数据，避免数据冲突"""
import random
import string
import time
from faker import Faker

fake = Faker("zh_CN")


def generate_order_no(prefix="ORD") -> str:
    """生成唯一订单号"""
    timestamp = time.strftime("%Y%m%d%H%M%S")
    random_str = "".join(random.choices(string.digits, k=6))
    return f"{prefix}{timestamp}{random_str}"


def generate_refund_no() -> str:
    """生成唯一退款单号"""
    return generate_order_no("RFD")


def generate_user_id() -> str:
    """生成用户ID"""
    return f"U{random.randint(100000, 999999)}"


def generate_contract_no() -> str:
    """生成签约协议号"""
    return generate_order_no("CTR")


def generate_bank_card_no() -> str:
    """生成随机银行卡号"""
    return fake.credit_card_number(card_type=None)


def generate_amount(min_val=0.01, max_val=10000.00) -> float:
    """生成随机金额"""
    return round(random.uniform(min_val, max_val), 2)


def generate_mobile() -> str:
    """生成随机手机号"""
    return fake.phone_number()


def generate_id_card() -> str:
    """生成随机身份证号"""
    return fake.ssn()
