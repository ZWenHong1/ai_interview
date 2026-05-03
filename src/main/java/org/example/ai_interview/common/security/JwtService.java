package org.example.ai_interview.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

/*
 * JWT 服务。
 *
 * CTO 视角：
 * 认证签发和解析必须统一封装，避免业务层直接拼装 token。
 */
@Service
public class JwtService {

    /* JWT 配置。 */
    private final JwtProperties jwtProperties;

    public JwtService(JwtProperties jwtProperties) {
        /* 保存 JWT 配置依赖。 */
        this.jwtProperties = jwtProperties;
    }

    /*
     * 生成访问令牌。
     *
     * @param username 用户名
     * @param role 角色
     * @return JWT Token
     */
    public String generateAccessToken(String username, String role) {
        return generateAccessToken(username, role, null);
    }

    /*
     * 生成访问令牌。
     *
     * @param username 用户名
     * @param role 角色
     * @param tenantId 当前租户 ID
     * @return JWT Token
     */
    public String generateAccessToken(String username, String role, Long tenantId) {
        /* 获取当前时间。 */
        Instant now = Instant.now();

        /* 生成签名 JWT。 */
        return Jwts.builder()
                .subject(username)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(jwtProperties.getAccessTokenMinutes() * 60)))
                .claims(tenantId == null
                        ? Map.of("role", role)
                        : Map.of("role", role, "tenantId", tenantId))
                .signWith(secretKey())
                .compact();
    }

    /*
     * 解析 JWT Claims。
     *
     * @param token JWT Token
     * @return Claims
     */
    public Claims parseToken(String token) {
        /* 使用同一密钥校验并解析 token。 */
        return Jwts.parser()
                .verifyWith(secretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /*
     * 构造密钥对象。
     *
     * @return SecretKey
     */
    private SecretKey secretKey() {
        /* 使用固定长度的 UTF-8 字节数组构造 HMAC 密钥。 */
        return Keys.hmacShaKeyFor(jwtProperties.getJwtSecret().getBytes(StandardCharsets.UTF_8));
    }
}
