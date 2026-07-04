package com.quickbank.payment.service;

import com.quickbank.payment.entity.OperationLog;
import com.quickbank.payment.repository.OperationLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class OperationLogService {

    private static final Logger logger = LoggerFactory.getLogger(OperationLogService.class);

    private final OperationLogRepository operationLogRepository;

    public OperationLogService(OperationLogRepository operationLogRepository) {
        this.operationLogRepository = operationLogRepository;
    }

    @Async
    public void logOperation(String operatorId, String operationType, String operationModule,
                             String targetId, String targetType, String requestData,
                             String responseData, String clientIp, String deviceInfo,
                             String operationResult, String errorMessage) {
        try {
            String logNo = generateLogNo();

            OperationLog operationLog = OperationLog.builder()
                    .logNo(logNo)
                    .operatorId(operatorId)
                    .operationType(operationType)
                    .operationModule(operationModule)
                    .operationDesc(buildOperationDesc(operationType, targetId))
                    .targetId(targetId)
                    .targetType(targetType)
                    .requestData(truncateString(requestData, 2000))
                    .responseData(truncateString(responseData, 2000))
                    .clientIp(clientIp)
                    .deviceInfo(truncateString(deviceInfo, 500))
                    .operationResult(operationResult)
                    .errorMessage(truncateString(errorMessage, 1000))
                    .operationTime(LocalDateTime.now())
                    .build();

            operationLogRepository.save(operationLog);

            logger.debug("操作日志记录成功, logNo: {}, operationType: {}", logNo, operationType);

        } catch (Exception e) {
            logger.error("记录操作日志异常", e);
        }
    }

    private String generateLogNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "LOG" + timestamp + uuid;
    }

    private String buildOperationDesc(String operationType, String targetId) {
        return switch (operationType) {
            case "CONTRACT_SIGN" -> "签约操作";
            case "CONTRACT_RELEASE" -> "解约操作";
            case "PAYMENT" -> "支付操作";
            case "REFUND_APPLY" -> "退款申请";
            case "REFUND_AUDIT" -> "退款审核";
            case "ORDER_QUERY" -> "订单查询";
            case "LOGIN" -> "用户登录";
            case "LOGOUT" -> "用户退出";
            default -> operationType;
        };
    }

    private String truncateString(String str, int maxLength) {
        if (str == null) {
            return null;
        }
        return str.length() > maxLength ? str.substring(0, maxLength) : str;
    }
}