package com.quickbank.payment.service;

import com.quickbank.payment.dto.request.PaymentRequest;
import com.quickbank.payment.entity.BankCard;
import com.quickbank.payment.entity.Transaction;
import com.quickbank.payment.repository.BankCardRepository;
import com.quickbank.payment.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class RiskAssessmentService {

    private static final Logger logger = LoggerFactory.getLogger(RiskAssessmentService.class);

    private static final BigDecimal HIGH_AMOUNT_THRESHOLD = new BigDecimal("10000");
    private static final int FREQUENCY_THRESHOLD = 5;
    private static final int TIME_WINDOW_MINUTES = 10;

    private final TransactionRepository transactionRepository;
    private final BankCardRepository bankCardRepository;

    public RiskAssessmentService(TransactionRepository transactionRepository,
                                 BankCardRepository bankCardRepository) {
        this.transactionRepository = transactionRepository;
        this.bankCardRepository = bankCardRepository;
    }

    public String assessRisk(PaymentRequest request) {
        int riskScore = 0;

        riskScore += assessAmountRisk(request.getOrderAmount());
        riskScore += assessFrequencyRisk(request.getUserId());
        riskScore += assessCardRisk(request.getContractNo());
        riskScore += assessDeviceRisk(request.getDeviceInfo());
        riskScore += assessIpRisk(request.getClientIp());

        logger.info("风险评估完成, userId: {}, amount: {}, riskScore: {}", 
                request.getUserId(), request.getOrderAmount(), riskScore);

        if (riskScore >= 80) {
            return "HIGH";
        } else if (riskScore >= 40) {
            return "MEDIUM";
        } else {
            return "LOW";
        }
    }

    private int assessAmountRisk(BigDecimal amount) {
        if (amount.compareTo(HIGH_AMOUNT_THRESHOLD) > 0) {
            return 30;
        }
        return 0;
    }

    private int assessFrequencyRisk(String userId) {
        LocalDateTime startTime = LocalDateTime.now().minusMinutes(TIME_WINDOW_MINUTES);
        List<Transaction> recentTransactions = transactionRepository.findByUserId(userId)
                .stream()
                .filter(t -> t.getCreateTime().isAfter(startTime))
                .toList();

        if (recentTransactions.size() >= FREQUENCY_THRESHOLD) {
            return 40;
        } else if (recentTransactions.size() >= FREQUENCY_THRESHOLD / 2) {
            return 20;
        }
        return 0;
    }

    private int assessCardRisk(String contractNo) {
        BankCard bankCard = bankCardRepository.findByContractNo(contractNo).orElse(null);
        if (bankCard == null) {
            return 50;
        }

        if (!"ACTIVE".equals(bankCard.getContractStatus())) {
            return 50;
        }

        if (bankCard.getContractExpireTime() != null && 
                bankCard.getContractExpireTime().isBefore(LocalDateTime.now())) {
            return 30;
        }

        return 0;
    }

    private int assessDeviceRisk(String deviceInfo) {
        if (deviceInfo == null || deviceInfo.isEmpty()) {
            return 10;
        }
        return 0;
    }

    private int assessIpRisk(String clientIp) {
        if (clientIp == null || clientIp.isEmpty()) {
            return 10;
        }
        return 0;
    }
}