import requests
import json
import hashlib
from loguru import logger
from config.config import config


class BaseAPI:
    def __init__(self):
        self.base_url = config.base_url
        self.timeout = config.TIMEOUT
        self.session = requests.Session()
        self.session.headers.update({
            "Content-Type": "application/json",
            "Accept": "application/json"
        })
    
    def _build_url(self, endpoint):
        return f"{self.base_url}{endpoint}"
    
    def _generate_sign(self, data):
        sorted_data = sorted(data.items(), key=lambda x: x[0])
        sign_str = "&".join([f"{k}={v}" for k, v in sorted_data if v is not None])
        sign_str += "&secret=quickbank_secret_key"
        return hashlib.sha256(sign_str.encode()).hexdigest()
    
    def _generate_request_id(self):
        import uuid
        return str(uuid.uuid4()).replace("-", "")[:32]
    
    def post(self, endpoint, data=None, headers=None, **kwargs):
        url = self._build_url(endpoint)
        logger.info(f"POST request to: {url}, data: {data}")
        
        if data and "sign" not in data:
            data["requestId"] = data.get("requestId", self._generate_request_id())
            data["sign"] = self._generate_sign(data)
        
        try:
            response = self.session.post(url, json=data, headers=headers, timeout=self.timeout, **kwargs)
            logger.info(f"POST response status: {response.status_code}, body: {response.text}")
            return response
        except requests.exceptions.RequestException as e:
            logger.error(f"POST request failed: {e}")
            raise
    
    def get(self, endpoint, params=None, headers=None, **kwargs):
        url = self._build_url(endpoint)
        logger.info(f"GET request to: {url}, params: {params}")
        
        if params and "sign" not in params:
            params["requestId"] = params.get("requestId", self._generate_request_id())
            params["sign"] = self._generate_sign(params)
        
        try:
            response = self.session.get(url, params=params, headers=headers, timeout=self.timeout, **kwargs)
            logger.info(f"GET response status: {response.status_code}, body: {response.text}")
            return response
        except requests.exceptions.RequestException as e:
            logger.error(f"GET request failed: {e}")
            raise
    
    def put(self, endpoint, data=None, headers=None, **kwargs):
        url = self._build_url(endpoint)
        logger.info(f"PUT request to: {url}, data: {data}")
        
        if data and "sign" not in data:
            data["requestId"] = data.get("requestId", self._generate_request_id())
            data["sign"] = self._generate_sign(data)
        
        try:
            response = self.session.put(url, json=data, headers=headers, timeout=self.timeout, **kwargs)
            logger.info(f"PUT response status: {response.status_code}, body: {response.text}")
            return response
        except requests.exceptions.RequestException as e:
            logger.error(f"PUT request failed: {e}")
            raise
    
    def delete(self, endpoint, params=None, headers=None, **kwargs):
        url = self._build_url(endpoint)
        logger.info(f"DELETE request to: {url}, params: {params}")
        
        try:
            response = self.session.delete(url, params=params, headers=headers, timeout=self.timeout, **kwargs)
            logger.info(f"DELETE response status: {response.status_code}, body: {response.text}")
            return response
        except requests.exceptions.RequestException as e:
            logger.error(f"DELETE request failed: {e}")
            raise
    
    def close(self):
        self.session.close()