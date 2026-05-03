package org.example.ai_interview.common.ratelimit;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.TimeUnit;

/*
 * 基于 Redis 的滑动窗口限流拦截器。
 *
 * CTO 视角：
 * 支持按 IP、用户、接口维度限流，保护系统稳定性。
 */
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private final StringRedisTemplate redisTemplate;

    public RateLimitInterceptor(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        /* 获取客户端标识（优先用户，其次 IP） */
        String clientId = getClientId(request);

        /* 获取请求路径作为限流键 */
        String path = request.getRequestURI();

        /* 构建限流键 */
        String key = "rate_limit:" + clientId + ":" + path;

        /* 尝试增加计数 */
        Long count = redisTemplate.opsForValue().increment(key);

        /* 首次访问时设置过期时间（1分钟窗口） */
        if (count != null && count == 1) {
            redisTemplate.expire(key, 1, TimeUnit.MINUTES);
        }

        /* 超过限制（默认每分钟100次） */
        if (count != null && count > 100) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.getWriter().write("{\"code\":\"RATE_LIMIT_EXCEEDED\",\"message\":\"请求过于频繁，请稍后再试\"}");
            return false;
        }

        /* 设置限流响应头 */
        response.setHeader("X-Rate-Limit-Remaining", String.valueOf(Math.max(0, 100 - (count != null ? count : 0))));

        return true;
    }

    /*
     * 获取客户端标识。
     *
     * @param request HTTP 请求
     * @return 客户端标识
     */
    private String getClientId(HttpServletRequest request) {
        /* 优先使用用户标识 */
        String userId = request.getHeader("X-User-Id");
        if (userId != null && !userId.isBlank()) {
            return "user:" + userId;
        }

        /* 其次使用 IP */
        return "ip:" + request.getRemoteAddr();
    }
}
