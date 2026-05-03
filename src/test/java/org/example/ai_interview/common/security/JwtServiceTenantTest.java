package org.example.ai_interview.common.security;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/*
 * JWT 租户上下文测试。
 *
 * CTO 视角：
 * 只有把 tenantId 稳定写进 token 并能解析出来，后面的多租户数据过滤才有可信入口。
 */
class JwtServiceTenantTest {

    /*
     * 生成的访问令牌应该包含 tenantId claims。
     */
    @Test
    void generateAccessToken_shouldContainTenantIdClaim() {
        /* 准备 JWT 配置。 */
        JwtProperties jwtProperties = new JwtProperties();
        jwtProperties.setJwtSecret("ai-interview-enterprise-secret-key-2026");
        jwtProperties.setAccessTokenMinutes(120);
        JwtService jwtService = new JwtService(jwtProperties);

        /* 生成带 tenantId 的 token 并反解析。 */
        String token = jwtService.generateAccessToken("admin", "ADMIN", 88L);
        Claims claims = jwtService.parseToken(token);

        /* 断言 tenantId 已写入 claims。 */
        assertEquals("admin", claims.getSubject());
        assertEquals("ADMIN", String.valueOf(claims.get("role")));
        assertEquals(88L, claims.get("tenantId", Long.class));
    }
}
