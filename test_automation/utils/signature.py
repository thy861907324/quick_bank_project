"""签名工具：从 base_api 抽出，可复用"""
import hashlib
import uuid
from config.config import config


def generate_sign(data: dict) -> str:
    """生成 SHA256 签名：参数排序拼接 + 密钥"""
    sorted_data = sorted(data.items(), key=lambda x: x[0])
    secret_key = config.security.get("secret_key", "quickbank_secret_key")
    sign_str = "&".join([f"{k}={v}" for k, v in sorted_data if v is not None])
    sign_str += f"&secret={secret_key}"
    return hashlib.sha256(sign_str.encode()).hexdigest()


def generate_request_id() -> str:
    """生成请求唯一ID"""
    return str(uuid.uuid4()).replace("-", "")[:32]
