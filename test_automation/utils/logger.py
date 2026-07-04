"""结构化日志配置：控制台彩色输出 + 文件JSON输出 + 错误单独归档"""
import sys
from pathlib import Path
from loguru import logger


def setup_logger(logging_cfg=None):
    """初始化日志系统，在 conftest.py 会话级 fixture 中调用

    Args:
        logging_cfg: config.logging 字典，含 level/rotation/retention/json_format
    """
    if logging_cfg is None:
        logging_cfg = {"level": "INFO", "rotation": "1 day", "retention": "14 days", "json_format": True}

    logger.remove()  # 清除默认 handler

    # 1. 控制台：彩色精简格式（人读）
    logger.add(
        sys.stdout,
        level=logging_cfg.get("level", "INFO"),
        format="<green>{time:HH:mm:ss}</green> | <level>{level:<8}</level> | "
               "<cyan>{name}</cyan>:<cyan>{line}</cyan> - {message}",
        colorize=True,
    )

    # 2. 文件：JSON 结构化格式（机读，供 ELK 采集）
    log_dir = Path("reports/logs")
    log_dir.mkdir(parents=True, exist_ok=True)
    logger.add(
        log_dir / "run_{time:YYYYMMDD_HHmmss}.log",
        level=logging_cfg.get("level", "INFO"),
        rotation=logging_cfg.get("rotation", "1 day"),
        retention=logging_cfg.get("retention", "14 days"),
        serialize=logging_cfg.get("json_format", True),
        encoding="utf-8",
    )

    # 3. 错误日志单独归档
    logger.add(
        log_dir / "error_{time:YYYYMMDD}.log",
        level="ERROR",
        rotation="1 day",
        retention="30 days",
        encoding="utf-8",
    )

    return logger


def get_logger():
    return logger
