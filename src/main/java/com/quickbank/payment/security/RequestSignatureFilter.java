package com.quickbank.payment.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.util.StreamUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class RequestSignatureFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(RequestSignatureFilter.class);

    private static final Set<String> SKIP_PATHS = Set.of(
            "/api/v1/health",
            "/actuator",
            "/swagger-ui",
            "/v3/api-docs"
    );

    private final SignatureUtil signatureUtil;
    private final ObjectMapper objectMapper;

    public RequestSignatureFilter(SignatureUtil signatureUtil) {
        this.signatureUtil = signatureUtil;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String requestUri = request.getRequestURI();

        if (shouldSkip(requestUri)) {
            filterChain.doFilter(request, response);
            return;
        }

        String sign = request.getHeader("sign");
        if (sign == null || sign.isEmpty()) {
            sign = request.getParameter("sign");
        }

        if (sign == null || sign.isEmpty()) {
            logger.warn("请求缺少签名, uri: {}", requestUri);
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"code\":\"4006\",\"message\":\"请求签名不能为空\"}");
            return;
        }

        try {
            String requestBody = getRequestBody(request);
            Map<String, Object> params = new HashMap<>();

            if (requestBody != null && !requestBody.isEmpty()) {
                params = objectMapper.readValue(requestBody, Map.class);
            }

            for (Map.Entry<String, String[]> entry : request.getParameterMap().entrySet()) {
                String[] values = entry.getValue();
                if (values != null && values.length > 0) {
                    params.put(entry.getKey(), values[0]);
                }
            }

            String requestSign = params.remove("sign");
            if (requestSign == null) {
                requestSign = sign;
            }

            boolean verifySuccess = signatureUtil.verifySignData(params, requestSign);

            if (!verifySuccess) {
                logger.warn("请求签名验证失败, uri: {}", requestUri);
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.getWriter().write("{\"code\":\"4007\",\"message\":\"请求签名验证失败\"}");
                return;
            }

            CachedBodyHttpServletRequest wrappedRequest = new CachedBodyHttpServletRequest(request, requestBody);
            filterChain.doFilter(wrappedRequest, response);

        } catch (Exception e) {
            logger.error("签名验证异常, uri: {}", requestUri, e);
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"code\":\"4008\",\"message\":\"签名验证异常\"}");
        }
    }

    private boolean shouldSkip(String requestUri) {
        return SKIP_PATHS.stream().anyMatch(requestUri::startsWith);
    }

    private String getRequestBody(HttpServletRequest request) throws IOException {
        String contentType = request.getContentType();
        if (contentType == null || !contentType.startsWith("application/json")) {
            return null;
        }
        return StreamUtils.copyToString(request.getInputStream(), StandardCharsets.UTF_8);
    }

    private static class CachedBodyHttpServletRequest extends HttpServletRequestWrapper {

        private final String body;

        public CachedBodyHttpServletRequest(HttpServletRequest request, String body) {
            super(request);
            this.body = body;
        }

        @Override
        public ServletInputStream getInputStream() throws IOException {
            final ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8));
            return new ServletInputStream() {
                @Override
                public boolean isFinished() {
                    return byteArrayInputStream.available() == 0;
                }

                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setReadListener(ReadListener readListener) {
                    throw new UnsupportedOperationException();
                }

                @Override
                public int read() throws IOException {
                    return byteArrayInputStream.read();
                }
            };
        }

        @Override
        public BufferedReader getReader() throws IOException {
            return new BufferedReader(new InputStreamReader(this.getInputStream()));
        }
    }
}