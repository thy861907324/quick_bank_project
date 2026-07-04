package com.quickbank.payment.service;

import com.quickbank.payment.entity.Order;
import com.quickbank.payment.entity.Transaction;
import com.quickbank.payment.repository.OrderRepository;
import com.quickbank.payment.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MonitoringService {

    private static final Logger logger = LoggerFactory.getLogger(MonitoringService.class);

    @Value("${payment.monitoring.failure-rate-threshold:0.1}")
    private double failureRateThreshold;

    @Value("${payment.monitoring.timeout-check-interval:60000}")
    private long timeoutCheckInterval;

    @Value("${payment.monitoring.alert-enabled:true}")
    private boolean alertEnabled;

    private final OrderRepository orderRepository;
    private final TransactionRepository transactionRepository;

    public MonitoringService(OrderRepository orderRepository,
                            TransactionRepository transactionRepository) {
        this.orderRepository = orderRepository;
        this.transactionRepository = transactionRepository;
    }

    @Scheduled(fixedDelayString = "${payment.monitoring.timeout-check-interval:60000}")
    public void checkTimeoutOrders() {
        LocalDateTime now = LocalDateTime.now();
        List<Order> timeoutOrders = orderRepository.findTimeoutOrders(now);

        if (!timeoutOrders.isEmpty()) {
            logger.warn("发现超时订单, 数量: {}", timeoutOrders.size());
            orderRepository.timeoutOrders(now);
            
            if (alertEnabled) {
                sendAlert("ORDER_TIMEOUT", 
                        "发现" + timeoutOrders.size() + "个超时订单", 
                        "订单号: " + timeoutOrders.stream().map(Order::getOrderNo).toList());
            }
        }
    }

    @Scheduled(fixedDelay = 300000)
    public void checkTransactionFailureRate() {
        LocalDateTime startTime = LocalDateTime.now().minusMinutes(5);
        List<Transaction> recentTransactions = transactionRepository.findAll().stream()
                .filter(t -> t.getCreateTime().isAfter(startTime))
                .toList();

        if (recentTransactions.isEmpty()) {
            return;
        }

        long successCount = recentTransactions.stream()
                .filter(t -> "SUCCESS".equals(t.getTransactionStatus()))
                .count();
        long failureCount = recentTransactions.stream()
                .filter(t -> "FAILED".equals(t.getTransactionStatus()))
                .count();

        double failureRate = (double) failureCount / recentTransactions.size();

        if (failureRate > failureRateThreshold) {
            logger.error("交易失败率过高, 失败率: {}, 总交易数: {}, 失败数: {}", 
                    failureRate, recentTransactions.size(), failureCount);
            
            if (alertEnabled) {
                sendAlert("TRANSACTION_FAILURE_RATE_HIGH", 
                        "交易失败率过高: " + String.format("%.2f%%", failureRate * 100),
                        "最近5分钟总交易: " + recentTransactions.size() + ", 失败: " + failureCount);
            }
        }
    }

    @Scheduled(fixedDelay = 600000)
    public void checkPendingTransactions() {
        List<Transaction> pendingTransactions = transactionRepository.findPendingTransactions();

        if (!pendingTransactions.isEmpty()) {
            logger.warn("发现处理中的交易, 数量: {}", pendingTransactions.size());
            
            if (alertEnabled && pendingTransactions.size() > 100) {
                sendAlert("PENDING_TRANSACTIONS_HIGH", 
                        "处理中的交易数量过高: " + pendingTransactions.size(),
                        "请检查系统处理能力");
            }
        }
    }

    private void sendAlert(String alertType, String title, String content) {
        try {
            logger.info("发送告警, type: {}, title: {}, content: {}", alertType, title, content);
        } catch (Exception e) {
            logger.error("发送告警失败", e);
        }
    }
}