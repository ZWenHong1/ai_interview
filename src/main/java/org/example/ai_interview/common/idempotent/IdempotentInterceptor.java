package org.example.ai_interview.common.idempotent;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.TimeUnit;

/*
 * 接口幂等拦截器。
 *
 * CTO 视角：
 * 基于 Redis 实现接口幂等，防止重复提交。
 * 客户端需要在请求头中携带 X-Idempotent-Key。
 */
@Component
public class IdempotentInterceptor implements HandlerInterceptor {

    private final StringRedisTemplate redisTemplate;

    public IdempotentInterceptor(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        /* 只对 POST/PUT/DELETE 请求做幂等校验 */
        String method = request.getMethod();
        if (!"POST".equals(method) && !"PUT".equals(method) && !"DELETE".equals(method)) {
            return true;
        }

        /* 获取幂等 Key */
        String idempotentKey = request.getHeader("X-Idempotent-Key");
        if (idempotentKey == null || idempotentKey.isBlank()) {
            /* 没有幂等 Key 时放行，不做幂等校验 */
            return true;
        }

        /* 构建 Redis 键 */
        String redisKey = "idempotent:" + idempotentKey;

        /* 尝试设置键（NX 表示只有不存在时才设置） */
        Boolean success = redisTemplate.opsForValue().setIfAbsent(redisKey, "1", 24, TimeUnit.HOURS);

        if (Boolean.FALSE.equals(success)) {
            /* 键已存在，说明是重复请求 */
            response.setStatus(HttpStatus.CONFLICT.value());
            response.getWriter().write("{\"code\":\"IDEMPOTENT_DUPLICATE\",\"message\":\"重复请求，请勿重复提交\"}");
            return false;
        }

        return true;
    }
}
