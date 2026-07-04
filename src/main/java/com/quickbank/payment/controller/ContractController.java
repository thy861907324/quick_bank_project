package com.quickbank.payment.controller;

import com.quickbank.payment.dto.request.ContractSignRequest;
import com.quickbank.payment.dto.response.ApiResponse;
import com.quickbank.payment.dto.response.ContractSignResponse;
import com.quickbank.payment.service.ContractService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/v1/contract")
public class ContractController {

    private static final Logger logger = LoggerFactory.getLogger(ContractController.class);

    private final ContractService contractService;

    public ContractController(ContractService contractService) {
        this.contractService = contractService;
    }

    @PostMapping("/sign")
    public ResponseEntity<ContractSignResponse> signContract(@Valid @RequestBody ContractSignRequest request,
                                                              HttpServletRequest httpRequest) {
        logger.info("收到签约请求, userId: {}, cardNo: {}", request.getUserId(), 
                request.getCardNo() != null ? request.getCardNo().substring(0, 4) + "****" + request.getCardNo().substring(request.getCardNo().length() - 4) : "null");

        String clientIp = getClientIp(httpRequest);

        ContractSignResponse response = contractService.signContract(request, clientIp);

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