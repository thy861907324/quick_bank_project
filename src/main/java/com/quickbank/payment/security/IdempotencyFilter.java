package com.quickbank.payment.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public class IdempotencyFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(IdempotencyFilter.class);

    private static final Set<String> SKIP_PATHS = Set.of(
            "/api/v1/health",
            "/actuator",
            "/swagger-ui",
            "/v3/api-docs"
    );

    private static final Set<String> IDempotent_METHODS = Set.of("POST", "PUT", "DELETE");

    private static final String IDEMPOTENCY_KEY_PREFIX = "idempotency:";
    private static final long IDEMPOTENCY_EXPIRE_MINUTES = 5;

    private final RedisTemplate<String, Object> redisTemplate;

    public IdempotencyFilter(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String requestUri = request.getRequestURI();
        String requestMethod = request.getMethod();

        if (shouldSkip(requestUri, requestMethod)) {
            filterChain.doFilter(request, response);
            return;
        }

        String requestId = request.getHeader("X-Request-Id");
        if (requestId == null || requestId.isEmpty()) {
            requestId = request.getParameter("requestId");
        }

        if (requestId == null || requestId.isEmpty()) {
            logger.warn("请求缺少requestId, uri: {}, method: {}", requestUri, requestMethod);
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"code\":\"4009\",\"message\":\"请求唯一ID不能为空\"}");
            return;
        }

        String idempotencyKey = IDEMPOTENCY_KEY_PREFIX + requestId;

        Boolean exists = redisTemplate.hasKey(idempotencyKey);
        if (exists != null && exists) {
            logger.warn("重复请求, requestId: {}, uri: {}", requestId, requestUri);
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"code\":\"4010\",\"message\":\"重复请求，请稍后重试\"}");
            return;
        }

        redisTemplate.opsForValue().set(idempotencyKey, "processing", IDEMPOTENCY_EXPIRE_MINUTES, TimeUnit.MINUTES);

        try {
            filterChain.doFilter(request, response);
        } finally {
            if (response.getStatus() == HttpServletResponse.SC_OK) {
                redisTemplate.expire(idempotencyKey, IDEMPOTENCY_EXPIRE_MINUTES, TimeUnit.MINUTES);
            } else {
                redisTemplate.delete(idempotencyKey);
            }
        }
    }

    private boolean shouldSkip(String requestUri, String requestMethod) {
        if (!IDempotent_METHODS.contains(requestMethod)) {
            return true;
        }
        return SKIP_PATHS.stream().anyMatch(requestUri::startsWith);
    }
}