import os
from enum import Enum


class Environment(Enum):
    LOCAL = "local"
    TEST = "test"
    PROD = "prod"


class Config:
    ENV = os.getenv("TEST_ENV", Environment.LOCAL.value)
    
    BASE_URLS = {
        Environment.LOCAL.value: "http://localhost:8080",
        Environment.TEST.value: "http://test-api.quickbank.com",
        Environment.PROD.value: "http://api.quickbank.com"
    }
    
    @property
    def base_url(self):
        return self.BASE_URLS[self.ENV]
    
    TIMEOUT = 30
    RETRY_COUNT = 3
    RETRY_DELAY = 1
    
    SIGN_ALGORITHM = "SHA256withRSA"
    PRIVATE_KEY_PATH = "certs/private_key.pem"
    PUBLIC_KEY_PATH = "certs/public_key.pem"


config = Config()