"""基础 API 类：会话管理、请求封装、签名注入"""
import time
import requests
from loguru import logger
from config.config import config
from utils.signature import generate_sign, generate_request_id


class BaseAPI:
    def __init__(self):
        self.base_url = config.base_url
        self.timeout = config.timeout
        self.session = requests.Session()
        self.session.headers.update({
            "Content-Type": "application/json",
            "Accept": "application/json"
        })

    def _build_url(self, endpoint):
        return f"{self.base_url}{endpoint}"

    def _inject_sign(self, data):
        """注入 requestId 和 sign（如果尚未提供）"""
        if data and "sign" not in data:
            data["requestId"] = data.get("requestId", generate_request_id())
            data["sign"] = generate_sign(data)
        return data

    def post(self, endpoint, data=None, headers=None, **kwargs):
        url = self._build_url(endpoint)
        data = self._inject_sign(data)
        logger.info(f"POST {url} | data={data}")
        start = time.time()
        try:
            response = self.session.post(url, json=data, headers=headers, timeout=self.timeout, **kwargs)
            elapsed_ms = int((time.time() - start) * 1000)
            logger.info(f"RESP {response.status_code} | {elapsed_ms}ms | body={response.text}")
            response.elapsed_ms = elapsed_ms
            return response
        except requests.exceptions.RequestException as e:
            logger.error(f"POST 请求失败: {url} | {e}")
            raise

    def get(self, endpoint, params=None, headers=None, **kwargs):
        url = self._build_url(endpoint)
        params = self._inject_sign(params)
        logger.info(f"GET {url} | params={params}")
        start = time.time()
        try:
            response = self.session.get(url, params=params, headers=headers, timeout=self.timeout, **kwargs)
            elapsed_ms = int((time.time() - start) * 1000)
            logger.info(f"RESP {response.status_code} | {elapsed_ms}ms | body={response.text}")
            response.elapsed_ms = elapsed_ms
            return response
        except requests.exceptions.RequestException as e:
            logger.error(f"GET 请求失败: {url} | {e}")
            raise

    def put(self, endpoint, data=None, headers=None, **kwargs):
        url = self._build_url(endpoint)
        data = self._inject_sign(data)
        logger.info(f"PUT {url} | data={data}")
        start = time.time()
        try:
            response = self.session.put(url, json=data, headers=headers, timeout=self.timeout, **kwargs)
            elapsed_ms = int((time.time() - start) * 1000)
            logger.info(f"RESP {response.status_code} | {elapsed_ms}ms | body={response.text}")
            response.elapsed_ms = elapsed_ms
            return response
        except requests.exceptions.RequestException as e:
            logger.error(f"PUT 请求失败: {url} | {e}")
            raise

    def delete(self, endpoint, params=None, headers=None, **kwargs):
        url = self._build_url(endpoint)
        logger.info(f"DELETE {url} | params={params}")
        start = time.time()
        try:
            response = self.session.delete(url, params=params, headers=headers, timeout=self.timeout, **kwargs)
            elapsed_ms = int((time.time() - start) * 1000)
            logger.info(f"RESP {response.status_code} | {elapsed_ms}ms | body={response.text}")
            response.elapsed_ms = elapsed_ms
            return response
        except requests.exceptions.RequestException as e:
            logger.error(f"DELETE 请求失败: {url} | {e}")
            raise

    def close(self):
        self.session.close()
