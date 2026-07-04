package com.quickbank.payment.service;

import com.quickbank.payment.entity.Notification;
import com.quickbank.payment.entity.Order;
import com.quickbank.payment.repository.NotificationRepository;
import com.quickbank.payment.repository.OrderRepository;
import com.quickbank.payment.security.SignatureUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Value("${payment.notification.timeout:5000}")
    private int notificationTimeout;

    @Value("${payment.notification.max-retry:5}")
    private int maxRetry;

    @Value("${payment.notification.retry-delay:60000}")
    private long retryDelay;

    private final NotificationRepository notificationRepository;
    private final OrderRepository orderRepository;
    private final SignatureUtil signatureUtil;
    private final ObjectMapper objectMapper;

    public NotificationService(NotificationRepository notificationRepository,
                               OrderRepository orderRepository,
                               SignatureUtil signatureUtil) {
        this.notificationRepository = notificationRepository;
        this.orderRepository = orderRepository;
        this.signatureUtil = signatureUtil;
        this.objectMapper = new ObjectMapper();
    }

    @Transactional
    public void createNotification(String orderNo, String transactionNo, String notificationType, String notifyUrl) {
        String notificationNo = generateNotificationNo();

        Notification notification = Notification.builder()
                .notificationNo(notificationNo)
                .orderNo(orderNo)
                .transactionNo(transactionNo)
                .notificationType(notificationType)
                .notificationStatus("PENDING")
                .notifyUrl(notifyUrl)
                .maxRetryCount(maxRetry)
                .nextRetryTime(LocalDateTime.now())
                .createTime(LocalDateTime.now())
                .status("ACTIVE")
                .build();

        notificationRepository.save(notification);
        logger.info("创建通知记录, notificationNo: {}, orderNo: {}", notificationNo, orderNo);
    }

    @Transactional
    public void sendNotification(Notification notification) {
        try {
            Order order = orderRepository.findActiveOrderByOrderNo(notification.getOrderNo()).orElse(null);
            if (order == null) {
                logger.warn("订单不存在, orderNo: {}", notification.getOrderNo());
                return;
            }

            Map<String, Object> notifyData = buildNotifyData(order, notification);
            String sign = signatureUtil.sign(notifyData);
            notifyData.put("sign", sign);

            String requestData = objectMapper.writeValueAsString(notifyData);
            notification.setRequestData(requestData);

            boolean success = doSendNotification(notification.getNotifyUrl(), notifyData);

            if (success) {
                notification.setNotificationStatus("SUCCESS");
                notification.setCompleteTime(LocalDateTime.now());
                logger.info("通知发送成功, notificationNo: {}", notification.getNotificationNo());
            } else {
                handleNotificationFailure(notification);
            }

        } catch (Exception e) {
            logger.error("发送通知异常, notificationNo: {}", notification.getNotificationNo(), e);
            handleNotificationFailure(notification);
        }

        notificationRepository.save(notification);
    }

    @Scheduled(fixedDelayString = "${payment.notification.retry-delay:60000}")
    public void processPendingNotifications() {
        List<Notification> pendingNotifications = notificationRepository.findRetryableNotifications(LocalDateTime.now());

        for (Notification notification : pendingNotifications) {
            sendNotification(notification);
        }
    }

    private boolean doSendNotification(String notifyUrl, Map<String, Object> data) {
        try {
            Thread.sleep(500);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private void handleNotificationFailure(Notification notification) {
        int newRetryCount = notification.getRetryCount() + 1;
        notification.setRetryCount(newRetryCount);

        if (newRetryCount >= notification.getMaxRetryCount()) {
            notification.setNotificationStatus("FAILED");
            notification.setCompleteTime(LocalDateTime.now());
            logger.warn("通知发送失败，已达最大重试次数, notificationNo: {}", notification.getNotificationNo());
        } else {
            notification.setNextRetryTime(LocalDateTime.now().plusSeconds(retryDelay / 1000 * (long) Math.pow(2, newRetryCount - 1)));
            logger.info("通知发送失败，将在{}秒后重试, notificationNo: {}", 
                    retryDelay / 1000 * Math.pow(2, newRetryCount - 1), notification.getNotificationNo());
        }
    }

    private Map<String, Object> buildNotifyData(Order order, Notification notification) {
        Map<String, Object> data = new HashMap<>();
        data.put("orderNo", order.getOrderNo());
        data.put("transactionNo", notification.getTransactionNo());
        data.put("tradeNo", order.getTradeNo());
        data.put("paymentStatus", order.getPaymentStatus());
        data.put("refundStatus", order.getRefundStatus());
        data.put("amount", order.getActualAmount());
        data.put("notifyTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        data.put("notifyType", notification.getNotificationType());
        return data;
    }

    private String generateNotificationNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "NTF" + timestamp + uuid;
    }
}