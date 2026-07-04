package com.quickbank.payment.service;

import com.quickbank.payment.dto.request.ContractSignRequest;
import com.quickbank.payment.dto.response.ContractSignResponse;
import com.quickbank.payment.entity.BankCard;
import com.quickbank.payment.entity.User;
import com.quickbank.payment.repository.BankCardRepository;
import com.quickbank.payment.repository.UserRepository;
import com.quickbank.payment.security.EncryptionUtil;
import com.quickbank.payment.security.SignatureUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class ContractService {

    private static final Logger logger = LoggerFactory.getLogger(ContractService.class);

    private final BankCardRepository bankCardRepository;
    private final UserRepository userRepository;
    private final EncryptionUtil encryptionUtil;
    private final SignatureUtil signatureUtil;
    private final OperationLogService operationLogService;

    public ContractService(BankCardRepository bankCardRepository,
                          UserRepository userRepository,
                          EncryptionUtil encryptionUtil,
                          SignatureUtil signatureUtil,
                          OperationLogService operationLogService) {
        this.bankCardRepository = bankCardRepository;
        this.userRepository = userRepository;
        this.encryptionUtil = encryptionUtil;
        this.signatureUtil = signatureUtil;
        this.operationLogService = operationLogService;
    }

    @Transactional
    public ContractSignResponse signContract(ContractSignRequest request, String clientIp) {
        logger.info("开始签约流程, userId: {}", request.getUserId());

        try {
            User user = userRepository.findActiveUserByUserId(request.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("用户不存在或已禁用"));

            if (!user.getIdCard().equals(request.getIdCard())) {
                throw new IllegalArgumentException("身份证号与用户信息不匹配");
            }

            if (!user.getMobile().equals(request.getMobile())) {
                throw new IllegalArgumentException("手机号与用户信息不匹配");
            }

            validateCardInfo(request);

            String encryptedCardNo = encryptionUtil.encrypt(request.getCardNo());
            String cvv2Hash = encryptionUtil.hash(request.getCvv2());
            String cardNoMasked = encryptionUtil.maskCardNumber(request.getCardNo());

            String contractNo = generateContractNo();
            LocalDateTime contractTime = LocalDateTime.now();
            LocalDateTime expireTime = contractTime.plusYears(3);

            BankCard bankCard = BankCard.builder()
                    .userId(request.getUserId())
                    .cardNo(encryptedCardNo)
                    .cardNoMasked(cardNoMasked)
                    .cardType(determineCardType(request.getCardNo()))
                    .bankCode(determineBankCode(request.getCardNo()))
                    .bankName(determineBankName(request.getCardNo()))
                    .cardholderName(request.getCardholderName())
                    .expireDate(request.getExpireDate())
                    .contractNo(contractNo)
                    .contractStatus("ACTIVE")
                    .contractTime(contractTime)
                    .contractExpireTime(expireTime)
                    .isDefault(false)
                    .cvv2Hash(cvv2Hash)
                    .status("ACTIVE")
                    .build();

            bankCardRepository.save(bankCard);

            operationLogService.logOperation(
                    request.getUserId(),
                    "CONTRACT_SIGN",
                    "签约",
                    contractNo,
                    "BANK_CARD",
                    request.toString(),
                    "签约成功",
                    clientIp,
                    request.getDeviceInfo(),
                    "SUCCESS",
                    null
            );

            logger.info("签约成功, contractNo: {}", contractNo);

            ContractSignResponse response = ContractSignResponse.success(
                    contractNo,
                    cardNoMasked,
                    bankCard.getBankCode(),
                    bankCard.getBankName(),
                    bankCard.getCardType(),
                    contractTime,
                    expireTime,
                    null
            );
            response.setSign(signatureUtil.sign(response));

            return response;

        } catch (IllegalArgumentException e) {
            logger.error("签约参数验证失败: {}", e.getMessage());
            operationLogService.logOperation(
                    request.getUserId(),
                    "CONTRACT_SIGN",
                    "签约",
                    null,
                    "BANK_CARD",
                    request.toString(),
                    null,
                    clientIp,
                    request.getDeviceInfo(),
                    "FAILED",
                    e.getMessage()
            );
            return ContractSignResponse.error("4001", e.getMessage());
        } catch (Exception e) {
            logger.error("签约异常", e);
            operationLogService.logOperation(
                    request.getUserId(),
                    "CONTRACT_SIGN",
                    "签约",
                    null,
                    "BANK_CARD",
                    request.toString(),
                    null,
                    clientIp,
                    request.getDeviceInfo(),
                    "FAILED",
                    e.getMessage()
            );
            return ContractSignResponse.error("5001", "签约失败，请稍后重试");
        }
    }

    private void validateCardInfo(ContractSignRequest request) {
        if (!isValidCardNumber(request.getCardNo())) {
            throw new IllegalArgumentException("银行卡号格式不正确");
        }

        if (!isValidExpireDate(request.getExpireDate())) {
            throw new IllegalArgumentException("银行卡有效期格式不正确或已过期");
        }

        if (!isValidCvv2(request.getCvv2())) {
            throw new IllegalArgumentException("CVV2格式不正确");
        }
    }

    private boolean isValidCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 16 || cardNumber.length() > 19) {
            return false;
        }
        if (!cardNumber.matches("^\\d+$")) {
            return false;
        }
        return luhnCheck(cardNumber);
    }

    private boolean luhnCheck(String cardNumber) {
        int sum = 0;
        boolean alternate = false;
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int digit = Integer.parseInt(cardNumber.substring(i, i + 1));
            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            alternate = !alternate;
        }
        return sum % 10 == 0;
    }

    private boolean isValidExpireDate(String expireDate) {
        if (expireDate == null || !expireDate.matches("^(0[1-9]|1[0-2])/\\d{2}$")) {
            return false;
        }
        String[] parts = expireDate.split("/");
        int month = Integer.parseInt(parts[0]);
        int year = Integer.parseInt("20" + parts[1]);

        LocalDateTime now = LocalDateTime.now();
        int currentYear = now.getYear();
        int currentMonth = now.getMonthValue();

        if (year < currentYear || (year == currentYear && month < currentMonth)) {
            return false;
        }
        return true;
    }

    private boolean isValidCvv2(String cvv2) {
        return cvv2 != null && cvv2.matches("^\\d{3,4}$");
    }

    private String determineCardType(String cardNumber) {
        if (cardNumber.startsWith("4")) {
            return "VISA";
        } else if (cardNumber.startsWith("5") || cardNumber.startsWith("2")) {
            return "MASTERCARD";
        } else if (cardNumber.startsWith("62")) {
            return "UNIONPAY";
        } else if (cardNumber.startsWith("3")) {
            return "AMERICAN_EXPRESS";
        }
        return "OTHER";
    }

    private String determineBankCode(String cardNumber) {
        if (cardNumber.startsWith("622202") || cardNumber.startsWith("622203")) {
            return "ICBC";
        } else if (cardNumber.startsWith("622848")) {
            return "ABC";
        } else if (cardNumber.startsWith("622700")) {
            return "BOC";
        } else if (cardNumber.startsWith("622588")) {
            return "CCB";
        } else if (cardNumber.startsWith("622909")) {
            return "CMB";
        }
        return "OTHER";
    }

    private String determineBankName(String cardNumber) {
        String bankCode = determineBankCode(cardNumber);
        return switch (bankCode) {
            case "ICBC" -> "中国工商银行";
            case "ABC" -> "中国农业银行";
            case "BOC" -> "中国银行";
            case "CCB" -> "中国建设银行";
            case "CMB" -> "招商银行";
            default -> "其他银行";
        };
    }

    private String generateContractNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "CNT" + timestamp + uuid;
    }
}