package com.quickbank.payment.controller;

import com.quickbank.payment.dto.request.OrderQueryRequest;
import com.quickbank.payment.dto.response.OrderQueryResponse;
import com.quickbank.payment.service.OrderQueryService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/v1/order")
@Validated
public class OrderQueryController {

    private static final Logger logger = LoggerFactory.getLogger(OrderQueryController.class);

    private final OrderQueryService orderQueryService;

    public OrderQueryController(OrderQueryService orderQueryService) {
        this.orderQueryService = orderQueryService;
    }

    @GetMapping("/query")
    public ResponseEntity<OrderQueryResponse> queryOrder(
            @RequestParam(required = false) @Size(max = 64, message = "订单号长度不能超过64位") String orderNo,
            @RequestParam(required = false) @Size(max = 64, message = "交易流水号长度不能超过64位") String transactionNo,
            @RequestParam(required = false) @Size(max = 64, message = "用户ID长度不能超过64位") String userId,
            @RequestParam(required = false) @Size(max = 64, message = "签约号长度不能超过64位") String contractNo,
            @RequestParam @NotBlank(message = "请求唯一ID不能为空") @Size(max = 64, message = "请求唯一ID长度不能超过64位") String requestId,
            @RequestParam @NotBlank(message = "签名不能为空") String sign,
            HttpServletRequest httpRequest) {
        
        logger.info("收到订单查询请求, orderNo: {}, transactionNo: {}", orderNo, transactionNo);

        String clientIp = getClientIp(httpRequest);

        OrderQueryRequest request = OrderQueryRequest.builder()
                .orderNo(orderNo)
                .transactionNo(transactionNo)
                .userId(userId)
                .contractNo(contractNo)
                .requestId(requestId)
                .sign(sign)
                .build();

        OrderQueryResponse response = orderQueryService.queryOrder(request, clientIp);

        if ("0000".equals(response.getCode())) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}