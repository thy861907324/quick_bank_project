package com.quickbank.payment.service;

import com.quickbank.payment.dto.request.OrderQueryRequest;
import com.quickbank.payment.dto.response.OrderQueryResponse;
import com.quickbank.payment.entity.BankCard;
import com.quickbank.payment.entity.Order;
import com.quickbank.payment.entity.Refund;
import com.quickbank.payment.entity.Transaction;
import com.quickbank.payment.repository.BankCardRepository;
import com.quickbank.payment.repository.OrderRepository;
import com.quickbank.payment.repository.RefundRepository;
import com.quickbank.payment.repository.TransactionRepository;
import com.quickbank.payment.security.SignatureUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderQueryService {

    private static final Logger logger = LoggerFactory.getLogger(OrderQueryService.class);

    private final OrderRepository orderRepository;
    private final TransactionRepository transactionRepository;
    private final RefundRepository refundRepository;
    private final BankCardRepository bankCardRepository;
    private final SignatureUtil signatureUtil;

    public OrderQueryService(OrderRepository orderRepository,
                             TransactionRepository transactionRepository,
                             RefundRepository refundRepository,
                             BankCardRepository bankCardRepository,
                             SignatureUtil signatureUtil) {
        this.orderRepository = orderRepository;
        this.transactionRepository = transactionRepository;
        this.refundRepository = refundRepository;
        this.bankCardRepository = bankCardRepository;
        this.signatureUtil = signatureUtil;
    }

    public OrderQueryResponse queryOrder(OrderQueryRequest request, String clientIp) {
        logger.info("查询订单, orderNo: {}, transactionNo: {}", request.getOrderNo(), request.getTransactionNo());

        try {
            Order order = null;

            if (request.getOrderNo() != null && !request.getOrderNo().isEmpty()) {
                order = orderRepository.findActiveOrderByOrderNo(request.getOrderNo())
                        .orElseThrow(() -> new IllegalArgumentException("订单不存在"));
            } else if (request.getTransactionNo() != null && !request.getTransactionNo().isEmpty()) {
                Transaction transaction = transactionRepository.findActiveTransactionByTransactionNo(request.getTransactionNo())
                        .orElseThrow(() -> new IllegalArgumentException("交易记录不存在"));
                order = orderRepository.findActiveOrderByOrderNo(transaction.getOrderNo())
                        .orElseThrow(() -> new IllegalArgumentException("订单不存在"));
            } else {
                throw new IllegalArgumentException("请提供订单号或交易流水号");
            }

            if (request.getUserId() != null && !request.getUserId().isEmpty() && !order.getUserId().equals(request.getUserId())) {
                throw new IllegalArgumentException("无权查询该订单");
            }

            Transaction transaction = transactionRepository.findLatestPaymentByOrderNo(order.getOrderNo()).orElse(null);

            List<Refund> refunds = refundRepository.findRefundsByOrderNo(order.getOrderNo());
            Refund latestRefund = refunds.isEmpty() ? null : refunds.get(0);

            BankCard bankCard = bankCardRepository.findActiveCardByContractNo(order.getContractNo()).orElse(null);

            OrderQueryResponse.OrderInfo orderInfo = OrderQueryResponse.OrderInfo.builder()
                    .orderNo(order.getOrderNo())
                    .userId(order.getUserId())
                    .contractNo(order.getContractNo())
                    .cardNoMasked(order.getCardNoMasked())
                    .bankCode(order.getBankCode())
                    .bankName(bankCard != null ? bankCard.getBankName() : null)
                    .orderAmount(order.getOrderAmount())
                    .actualAmount(order.getActualAmount())
                    .feeAmount(order.getFeeAmount())
                    .paymentStatus(order.getPaymentStatus())
                    .refundStatus(order.getRefundStatus())
                    .tradeNo(order.getTradeNo())
                    .channel(order.getChannel())
                    .orderDesc(order.getOrderDesc())
                    .createTime(order.getCreateTime())
                    .payTime(order.getPayTime())
                    .completeTime(order.getCompleteTime())
                    .timeoutTime(order.getTimeoutTime())
                    .build();

            OrderQueryResponse.TransactionInfo transactionInfo = null;
            if (transaction != null) {
                transactionInfo = OrderQueryResponse.TransactionInfo.builder()
                        .transactionNo(transaction.getTransactionNo())
                        .transactionType(transaction.getTransactionType())
                        .transactionStatus(transaction.getTransactionStatus())
                        .amount(transaction.getAmount())
                        .channel(transaction.getChannel())
                        .channelTransactionNo(transaction.getChannelTransactionNo())
                        .responseCode(transaction.getResponseCode())
                        .responseMessage(transaction.getResponseMessage())
                        .riskLevel(transaction.getRiskLevel())
                        .createTime(transaction.getCreateTime())
                        .completeTime(transaction.getCompleteTime())
                        .build();
            }

            OrderQueryResponse.RefundInfo refundInfo = null;
            if (latestRefund != null) {
                refundInfo = OrderQueryResponse.RefundInfo.builder()
                        .refundNo(latestRefund.getRefundNo())
                        .refundAmount(latestRefund.getRefundAmount())
                        .refundStatus(latestRefund.getRefundStatus())
                        .auditStatus(latestRefund.getAuditStatus())
                        .refundReason(latestRefund.getRefundReason())
                        .expectedArrivalTime(latestRefund.getExpectedArrivalTime())
                        .applyTime(latestRefund.getApplyTime())
                        .completeTime(latestRefund.getCompleteTime())
                        .build();
            }

            OrderQueryResponse response = OrderQueryResponse.success(orderInfo, transactionInfo, refundInfo, null);
            response.setSign(signatureUtil.sign(response));

            logger.info("查询订单成功, orderNo: {}", order.getOrderNo());
            return response;

        } catch (IllegalArgumentException e) {
            logger.error("订单查询失败: {}", e.getMessage());
            return OrderQueryResponse.error("4005", e.getMessage());
        } catch (Exception e) {
            logger.error("订单查询异常", e);
            return OrderQueryResponse.error("5005", "查询异常，请稍后重试");
        }
    }
}