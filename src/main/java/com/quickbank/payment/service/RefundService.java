package com.quickbank.payment.service;

import com.quickbank.payment.dto.request.RefundRequest;
import com.quickbank.payment.dto.response.RefundResponse;
import com.quickbank.payment.entity.Order;
import com.quickbank.payment.entity.Refund;
import com.quickbank.payment.entity.Transaction;
import com.quickbank.payment.repository.OrderRepository;
import com.quickbank.payment.repository.RefundRepository;
import com.quickbank.payment.repository.TransactionRepository;
import com.quickbank.payment.security.SignatureUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class RefundService {

    private static final Logger logger = LoggerFactory.getLogger(RefundService.class);

    @Value("${payment.limit.single-refund-max:50000}")
    private BigDecimal singleRefundMax;

    @Value("${payment.limit.daily-refund-max:100000}")
    private BigDecimal dailyRefundMax;

    @Value("${payment.refund.auto-audit:true}")
    private boolean autoAudit;

    private final RefundRepository refundRepository;
    private final OrderRepository orderRepository;
    private final TransactionRepository transactionRepository;
    private final SignatureUtil signatureUtil;
    private final OperationLogService operationLogService;
    private final RedisTemplate<String, Object> redisTemplate;

    public RefundService(RefundRepository refundRepository,
                         OrderRepository orderRepository,
                         TransactionRepository transactionRepository,
                         SignatureUtil signatureUtil,
                         OperationLogService operationLogService,
                         RedisTemplate<String, Object> redisTemplate) {
        this.refundRepository = refundRepository;
        this.orderRepository = orderRepository;
        this.transactionRepository = transactionRepository;
        this.signatureUtil = signatureUtil;
        this.operationLogService = operationLogService;
        this.redisTemplate = redisTemplate;
    }

    @Transactional
    public RefundResponse applyRefund(RefundRequest request, String clientIp) {
        logger.info("开始退款流程, orderNo: {}, refundNo: {}", request.getOrderNo(), request.getRefundNo());

        String requestIdKey = "request:id:" + request.getRequestId();
        Boolean isDuplicate = redisTemplate.opsForValue().setIfAbsent(requestIdKey, "1", 5, TimeUnit.MINUTES);
        if (isDuplicate != null && !isDuplicate) {
            logger.warn("重复请求, requestId: {}", request.getRequestId());
            return RefundResponse.error("4002", "重复请求");
        }

        try {
            if (refundRepository.existsByRefundNo(request.getRefundNo())) {
                Refund existingRefund = refundRepository.findActiveRefundByRefundNo(request.getRefundNo()).orElse(null);
                if (existingRefund != null) {
                    return buildRefundResponse(existingRefund);
                }
            }

            Order order = orderRepository.findActiveOrderByOrderNo(request.getOrderNo())
                    .orElseThrow(() -> new IllegalArgumentException("订单不存在"));

            if (!order.getUserId().equals(request.getUserId())) {
                throw new IllegalArgumentException("订单与用户不匹配");
            }

            if (!"SUCCESS".equals(order.getPaymentStatus())) {
                throw new IllegalArgumentException("订单未支付成功，无法退款");
            }

            Transaction transaction = transactionRepository.findLatestPaymentByOrderNo(request.getOrderNo())
                    .orElseThrow(() -> new IllegalArgumentException("交易记录不存在"));

            BigDecimal alreadyRefunded = refundRepository.sumRefundedAmount(request.getOrderNo());
            if (alreadyRefunded == null) {
                alreadyRefunded = BigDecimal.ZERO;
            }

            BigDecimal remainingAmount = order.getActualAmount().subtract(alreadyRefunded);

            if (request.getRefundAmount().compareTo(remainingAmount) > 0) {
                throw new IllegalArgumentException("退款金额超过可退金额");
            }

            if (request.getRefundAmount().compareTo(singleRefundMax) > 0) {
                throw new IllegalArgumentException("单笔退款金额超过限额");
            }

            String auditStatus = autoAudit ? "APPROVED" : "PENDING";
            String refundStatus = autoAudit ? "PROCESSING" : "APPLIED";

            Refund refund = Refund.builder()
                    .refundNo(request.getRefundNo())
                    .orderNo(request.getOrderNo())
                    .transactionNo(transaction.getTransactionNo())
                    .userId(request.getUserId())
                    .merchantId(request.getMerchantId())
                    .refundAmount(request.getRefundAmount())
                    .originalAmount(order.getActualAmount())
                    .refundStatus(refundStatus)
                    .auditStatus(auditStatus)
                    .refundReason(request.getRefundReason())
                    .channel(request.getChannel())
                    .expectedArrivalTime(LocalDateTime.now().plusDays(3))
                    .applyTime(LocalDateTime.now())
                    .status("ACTIVE")
                    .build();

            refund = refundRepository.save(refund);

            if (autoAudit) {
                processRefund(refund);
            }

            operationLogService.logOperation(
                    request.getUserId(),
                    "REFUND_APPLY",
                    "退款申请",
                    request.getRefundNo(),
                    "REFUND",
                    request.toString(),
                    "退款申请成功",
                    clientIp,
                    null,
                    "SUCCESS",
                    null
            );

            logger.info("退款申请成功, refundNo: {}, auditStatus: {}", request.getRefundNo(), auditStatus);

            return buildRefundResponse(refund);

        } catch (IllegalArgumentException e) {
            logger.error("退款参数验证失败: {}", e.getMessage());
            operationLogService.logOperation(
                    request.getUserId(),
                    "REFUND_APPLY",
                    "退款申请",
                    request.getRefundNo(),
                    "REFUND",
                    request.toString(),
                    null,
                    clientIp,
                    null,
                    "FAILED",
                    e.getMessage()
            );
            return RefundResponse.error("4004", e.getMessage());
        } catch (Exception e) {
            logger.error("退款异常", e);
            operationLogService.logOperation(
                    request.getUserId(),
                    "REFUND_APPLY",
                    "退款申请",
                    request.getRefundNo(),
                    "REFUND",
                    request.toString(),
                    null,
                    clientIp,
                    null,
                    "FAILED",
                    e.getMessage()
            );
            return RefundResponse.error("5004", "退款异常，请稍后重试");
        } finally {
            redisTemplate.delete(requestIdKey);
        }
    }

    @Transactional
    public void processRefund(Refund refund) {
        try {
            boolean refundSuccess = executeRefund(refund);

            if (refundSuccess) {
                refund.setRefundStatus("SUCCESS");
                refund.setChannelRefundNo(generateChannelRefundNo());
                refund.setResponseCode("0000");
                refund.setResponseMessage("退款成功");
                refund.setCompleteTime(LocalDateTime.now());
            } else {
                refund.setRefundStatus("FAILED");
                refund.setErrorCode("5005");
                refund.setErrorMessage("退款失败");
                refund.setCompleteTime(LocalDateTime.now());
            }

            refundRepository.save(refund);

            Order order = orderRepository.findActiveOrderByOrderNo(refund.getOrderNo()).orElse(null);
            if (order != null) {
                BigDecimal alreadyRefunded = refundRepository.sumRefundedAmount(refund.getOrderNo());
                if (alreadyRefunded != null && alreadyRefunded.compareTo(order.getActualAmount()) >= 0) {
                    order.setRefundStatus("FULL_REFUNDED");
                } else {
                    order.setRefundStatus("PARTIAL_REFUNDED");
                }
                orderRepository.save(order);
            }

        } catch (Exception e) {
            logger.error("处理退款异常, refundNo: {}", refund.getRefundNo(), e);
            refund.setRefundStatus("FAILED");
            refund.setErrorCode("5005");
            refund.setErrorMessage(e.getMessage());
            refundRepository.save(refund);
        }
    }

    private boolean executeRefund(Refund refund) {
        try {
            Thread.sleep(150);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private RefundResponse buildRefundResponse(Refund refund) {
        RefundResponse response = RefundResponse.success(
                refund.getRefundNo(),
                refund.getOrderNo(),
                refund.getTransactionNo(),
                refund.getRefundAmount(),
                refund.getOriginalAmount(),
                refund.getRefundStatus(),
                refund.getAuditStatus(),
                refund.getExpectedArrivalTime(),
                null
        );
        response.setSign(signatureUtil.sign(response));
        return response;
    }

    private String generateChannelRefundNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "RFD" + timestamp + uuid;
    }
}