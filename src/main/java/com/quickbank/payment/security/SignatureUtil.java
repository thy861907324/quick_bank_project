package com.quickbank.payment.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Map;
import java.util.TreeMap;

public class SignatureUtil {

    private static final Logger logger = LoggerFactory.getLogger(SignatureUtil.class);

    private static final String ALGORITHM = "SHA256withRSA";
    private static final String PRIVATE_KEY_PATH = "certs/private_key.pem";
    private static final String PUBLIC_KEY_PATH = "certs/public_key.pem";

    private PrivateKey privateKey;
    private PublicKey publicKey;

    private final ObjectMapper objectMapper;

    public SignatureUtil() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS);
        init();
    }

    private void init() {
        try {
            ClassPathResource privateKeyResource = new ClassPathResource(PRIVATE_KEY_PATH);
            ClassPathResource publicKeyResource = new ClassPathResource(PUBLIC_KEY_PATH);

            if (privateKeyResource.exists() && publicKeyResource.exists()) {
                privateKey = loadPrivateKeyFromResource(privateKeyResource);
                publicKey = loadPublicKeyFromResource(publicKeyResource);
                logger.info("RSA keys loaded from resources");
            } else {
                KeyPair keyPair = generateKeyPair();
                privateKey = keyPair.getPrivate();
                publicKey = keyPair.getPublic();
                logger.info("Generated new RSA key pair");
            }
        } catch (Exception e) {
            logger.error("Failed to initialize RSA keys, generating new pair", e);
            try {
                KeyPair keyPair = generateKeyPair();
                privateKey = keyPair.getPrivate();
                publicKey = keyPair.getPublic();
            } catch (NoSuchAlgorithmException ex) {
                throw new SecurityException("Failed to generate RSA key pair", ex);
            }
        }
    }

    public String sign(Object data) {
        try {
            String plainText = serializeData(data);

            Signature signature = Signature.getInstance(ALGORITHM);
            signature.initSign(privateKey);
            signature.update(plainText.getBytes(StandardCharsets.UTF_8));

            byte[] signBytes = signature.sign();
            return Base64.getEncoder().encodeToString(signBytes);
        } catch (Exception e) {
            throw new SecurityException("Sign failed", e);
        }
    }

    public boolean verify(Object data, String sign) {
        try {
            String plainText = serializeData(data);

            Signature signature = Signature.getInstance(ALGORITHM);
            signature.initVerify(publicKey);
            signature.update(plainText.getBytes(StandardCharsets.UTF_8));

            byte[] signBytes = Base64.getDecoder().decode(sign);
            return signature.verify(signBytes);
        } catch (Exception e) {
            throw new SecurityException("Verify sign failed", e);
        }
    }

    public String generateSignData(Map<String, Object> params) {
        Map<String, Object> sortedParams = new TreeMap<>(params);
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> entry : sortedParams.entrySet()) {
            if (entry.getValue() != null && !entry.getKey().equals("sign")) {
                sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
            }
        }
        if (sb.length() > 0) {
            sb.deleteCharAt(sb.length() - 1);
        }
        return sb.toString();
    }

    public boolean verifySignData(Map<String, Object> params, String sign) {
        String signData = generateSignData(params);
        try {
            Signature signature = Signature.getInstance(ALGORITHM);
            signature.initVerify(publicKey);
            signature.update(signData.getBytes(StandardCharsets.UTF_8));
            byte[] signBytes = Base64.getDecoder().decode(sign);
            return signature.verify(signBytes);
        } catch (Exception e) {
            throw new SecurityException("Verify sign data failed", e);
        }
    }

    private String serializeData(Object data) throws Exception {
        if (data instanceof Map) {
            return generateSignData((Map<String, Object>) data);
        }
        return objectMapper.writeValueAsString(data);
    }

    private PrivateKey loadPrivateKeyFromResource(ClassPathResource resource) throws Exception {
        try (InputStream is = resource.getInputStream()) {
            String privateKeyPem = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            String privateKeyPemClean = privateKeyPem.replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s+", "");
            byte[] keyBytes = Base64.getDecoder().decode(privateKeyPemClean);
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            return kf.generatePrivate(spec);
        }
    }

    private PublicKey loadPublicKeyFromResource(ClassPathResource resource) throws Exception {
        try (InputStream is = resource.getInputStream()) {
            String publicKeyPem = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            String publicKeyPemClean = publicKeyPem.replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s+", "");
            byte[] keyBytes = Base64.getDecoder().decode(publicKeyPemClean);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            return kf.generatePublic(spec);
        }
    }

    public KeyPair generateKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    public String getPublicKeyBase64() {
        return Base64.getEncoder().encodeToString(publicKey.getEncoded());
    }
}