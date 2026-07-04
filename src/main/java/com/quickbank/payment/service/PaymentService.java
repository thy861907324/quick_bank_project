package com.quickbank.payment.service;

import com.quickbank.payment.dto.request.PaymentRequest;
import com.quickbank.payment.dto.response.PaymentResponse;
import com.quickbank.payment.entity.BankCard;
import com.quickbank.payment.entity.Order;
import com.quickbank.payment.entity.Transaction;
import com.quickbank.payment.repository.BankCardRepository;
import com.quickbank.payment.repository.OrderRepository;
import com.quickbank.payment.repository.TransactionRepository;
import com.quickbank.payment.security.EncryptionUtil;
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
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    @Value("${payment.limit.single-payment-max:50000}")
    private BigDecimal singlePaymentMax;

    @Value("${payment.limit.daily-payment-max:200000}")
    private BigDecimal dailyPaymentMax;

    private final OrderRepository orderRepository;
    private final TransactionRepository transactionRepository;
    private final BankCardRepository bankCardRepository;
    private final EncryptionUtil encryptionUtil;
    private final SignatureUtil signatureUtil;
    private final OperationLogService operationLogService;
    private final RiskAssessmentService riskAssessmentService;
    private final RedisTemplate<String, Object> redisTemplate;

    public PaymentService(OrderRepository orderRepository,
                         TransactionRepository transactionRepository,
                         BankCardRepository bankCardRepository,
                         EncryptionUtil encryptionUtil,
                         SignatureUtil signatureUtil,
                         OperationLogService operationLogService,
                         RiskAssessmentService riskAssessmentService,
                         RedisTemplate<String, Object> redisTemplate) {
        this.orderRepository = orderRepository;
        this.transactionRepository = transactionRepository;
        this.bankCardRepository = bankCardRepository;
        this.encryptionUtil = encryptionUtil;
        this.signatureUtil = signatureUtil;
        this.operationLogService = operationLogService;
        this.riskAssessmentService = riskAssessmentService;
        this.redisTemplate = redisTemplate;
    }

    @Transactional
    public PaymentResponse pay(PaymentRequest request, String clientIp) {
        logger.info("开始支付流程, orderNo: {}, userId: {}", request.getOrderNo(), request.getUserId());

        try {
            if (orderRepository.existsByOrderNo(request.getOrderNo())) {
                Order existingOrder = orderRepository.findActiveOrderByOrderNo(request.getOrderNo()).orElse(null);
                if (existingOrder != null) {
                    Transaction existingTransaction = transactionRepository.findLatestPaymentByOrderNo(request.getOrderNo()).orElse(null);
                    if (existingTransaction != null && "SUCCESS".equals(existingTransaction.getTransactionStatus())) {
                        return buildPaymentResponse(existingOrder, existingTransaction);
                    }
                }
            }

            BankCard bankCard = bankCardRepository.findActiveCardByContractNo(request.getContractNo())
                    .orElseThrow(() -> new IllegalArgumentException("签约信息不存在或已失效"));

            if (!bankCard.getUserId().equals(request.getUserId())) {
                throw new IllegalArgumentException("签约信息与用户不匹配");
            }

            checkPaymentLimit(request.getUserId(), request.getOrderAmount());

            String riskLevel = riskAssessmentService.assessRisk(request);
            if ("HIGH".equals(riskLevel)) {
                throw new IllegalArgumentException("交易风险过高，请联系客服");
            }

            Order order = Order.builder()
                    .orderNo(request.getOrderNo())
                    .userId(request.getUserId())
                    .contractNo(request.getContractNo())
                    .cardNoMasked(bankCard.getCardNoMasked())
                    .bankCode(bankCard.getBankCode())
                    .orderAmount(request.getOrderAmount())
                    .actualAmount(request.getOrderAmount())
                    .feeAmount(BigDecimal.ZERO)
                    .paymentStatus("INIT")
                    .refundStatus("NONE")
                    .channel(request.getChannel())
                    .orderDesc(request.getOrderDesc())
                    .clientIp(clientIp)
                    .deviceInfo(request.getDeviceInfo())
                    .riskLevel(riskLevel)
                    .createTime(LocalDateTime.now())
                    .timeoutTime(LocalDateTime.now().plusMinutes(30))
                    .status("ACTIVE")
                    .build();

            order = orderRepository.save(order);

            String transactionNo = generateTransactionNo();
            String tradeNo = generateTradeNo();

            Transaction transaction = Transaction.builder()
                    .transactionNo(transactionNo)
                    .orderNo(request.getOrderNo())
                    .userId(request.getUserId())
                    .transactionType("PAYMENT")
                    .transactionStatus("PROCESSING")
                    .amount(request.getOrderAmount())
                    .channel(request.getChannel())
                    .contractNo(request.getContractNo())
                    .cardNoMasked(bankCard.getCardNoMasked())
                    .bankCode(bankCard.getBankCode())
                    .clientIp(clientIp)
                    .deviceInfo(request.getDeviceInfo())
                    .riskLevel(riskLevel)
                    .createTime(LocalDateTime.now())
                    .status("ACTIVE")
                    .build();

            transaction = transactionRepository.save(transaction);

            boolean paymentSuccess = processPayment(request, bankCard, transaction);

            if (paymentSuccess) {
                order.setPaymentStatus("SUCCESS");
                order.setTradeNo(tradeNo);
                order.setPayTime(LocalDateTime.now());
                order.setCompleteTime(LocalDateTime.now());
                orderRepository.save(order);

                transaction.setTransactionStatus("SUCCESS");
                transaction.setChannelTransactionNo(tradeNo);
                transaction.setResponseCode("0000");
                transaction.setResponseMessage("支付成功");
                transaction.setCompleteTime(LocalDateTime.now());
                transactionRepository.save(transaction);

                operationLogService.logOperation(
                        request.getUserId(),
                        "PAYMENT",
                        "支付",
                        transactionNo,
                        "TRANSACTION",
                        request.toString(),
                        "支付成功",
                        clientIp,
                        request.getDeviceInfo(),
                        "SUCCESS",
                        null
                );

                logger.info("支付成功, orderNo: {}, transactionNo: {}", request.getOrderNo(), transactionNo);

                return buildPaymentResponse(order, transaction);
            } else {
                order.setPaymentStatus("FAILED");
                order.setCompleteTime(LocalDateTime.now());
                orderRepository.save(order);

                transaction.setTransactionStatus("FAILED");
                transaction.setErrorCode("5000");
                transaction.setErrorMessage("支付失败");
                transaction.setCompleteTime(LocalDateTime.now());
                transactionRepository.save(transaction);

                operationLogService.logOperation(
                        request.getUserId(),
                        "PAYMENT",
                        "支付",
                        transactionNo,
                        "TRANSACTION",
                        request.toString(),
                        null,
                        clientIp,
                        request.getDeviceInfo(),
                        "FAILED",
                        "支付失败"
                );

                logger.warn("支付失败, orderNo: {}", request.getOrderNo());
                return PaymentResponse.error("5002", "支付失败");
            }

        } catch (IllegalArgumentException e) {
            logger.error("支付参数验证失败: {}", e.getMessage());
            operationLogService.logOperation(
                    request.getUserId(),
                    "PAYMENT",
                    "支付",
                    null,
                    "TRANSACTION",
                    request.toString(),
                    null,
                    clientIp,
                    request.getDeviceInfo(),
                    "FAILED",
                    e.getMessage()
            );
            return PaymentResponse.error("4003", e.getMessage());
        } catch (Exception e) {
            logger.error("支付异常", e);
            operationLogService.logOperation(
                    request.getUserId(),
                    "PAYMENT",
                    "支付",
                    null,
                    "TRANSACTION",
                    request.toString(),
                    null,
                    clientIp,
                    request.getDeviceInfo(),
                    "FAILED",
                    e.getMessage()
            );
            return PaymentResponse.error("5003", "支付异常，请稍后重试");
        } finally {
            redisTemplate.delete(requestIdKey);
        }
    }

    private void checkPaymentLimit(String userId, BigDecimal amount) {
        if (amount.compareTo(singlePaymentMax) > 0) {
            throw new IllegalArgumentException("单笔支付金额超过限额");
        }

        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime todayEnd = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);

        BigDecimal dailyAmount = orderRepository.sumDailyPaymentAmount(userId, todayStart, todayEnd);
        if (dailyAmount == null) {
            dailyAmount = BigDecimal.ZERO;
        }

        if (dailyAmount.add(amount).compareTo(dailyPaymentMax) > 0) {
            throw new IllegalArgumentException("今日支付金额已达上限");
        }
    }

    private boolean processPayment(PaymentRequest request, BankCard bankCard, Transaction transaction) {
        try {
            Thread.sleep(100);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private PaymentResponse buildPaymentResponse(Order order, Transaction transaction) {
        PaymentResponse response = PaymentResponse.success(
                order.getOrderNo(),
                transaction.getTransactionNo(),
                order.getTradeNo(),
                order.getOrderAmount(),
                order.getActualAmount(),
                order.getFeeAmount(),
                order.getPaymentStatus(),
                order.getCardNoMasked(),
                order.getBankCode(),
                order.getPayTime(),
                null
        );
        response.setSign(signatureUtil.sign(response));
        return response;
    }

    private String generateTransactionNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "TXN" + timestamp + uuid;
    }

    private String generateTradeNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        return "TRADE" + timestamp + uuid;
    }
}