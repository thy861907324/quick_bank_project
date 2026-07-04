"""配置加载入口：根据 TEST_ENV 环境变量加载对应 yaml 配置，单例模式"""
import os
import re
import yaml
from pathlib import Path
from enum import Enum


class Environment(Enum):
    LOCAL = "local"
    TEST = "test"
    PROD = "prod"


_ENV_VAR_PATTERN = re.compile(r"\$\{(\w+)\}")


def _resolve_env_vars(data):
    """递归替换 ${ENV_VAR} 为实际环境变量值"""
    if isinstance(data, dict):
        return {k: _resolve_env_vars(v) for k, v in data.items()}
    if isinstance(data, list):
        return [_resolve_env_vars(v) for v in data]
    if isinstance(data, str):
        match = _ENV_VAR_PATTERN.fullmatch(data)
        if match:
            return os.getenv(match.group(1), data)
    return data


class Config:
    _instance = None

    def __new__(cls):
        if cls._instance is None:
            cls._instance = super().__new__(cls)
            cls._instance._load()
        return cls._instance

    def _load(self):
        env = os.getenv("TEST_ENV", Environment.LOCAL.value)
        env_file = Path(__file__).parent / "envs" / f"{env}.yaml"
        if not env_file.exists():
            raise FileNotFoundError(f"环境配置文件不存在: {env_file}")
        with open(env_file, "r", encoding="utf-8") as f:
            raw = yaml.safe_load(f)
        self._data = _resolve_env_vars(raw)

    @property
    def env(self):
        return self._data["env"]

    @property
    def base_url(self):
        return self._data["app"]["base_url"]

    @property
    def timeout(self):
        return self._data["app"]["timeout"]

    @property
    def retry_count(self):
        return self._data["app"]["retry_count"]

    @property
    def retry_delay(self):
        return self._data["app"]["retry_delay"]

    @property
    def security(self):
        return self._data["security"]

    @property
    def logging(self):
        return self._data["logging"]

    @property
    def notify(self):
        return self._data["notify"]

    # 向后兼容：旧代码使用 config.TIMEOUT
    TIMEOUT = property(lambda self: self.timeout)


config = Config()
