package org.example.ai_interview.common.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/*
 * JWT 配置属性。
 *
 * CTO 视角：
 * 将 JWT 密钥和有效期收敛成配置对象，后续方便迁移到配置中心或密钥管理系统。
 */
@ConfigurationProperties(prefix = "app.security")
public class JwtProperties {

    /* JWT 密钥。 */
    private String jwtSecret;

    /* Access Token 有效分钟数。 */
    private long accessTokenMinutes;

    public String getJwtSecret() {
        return jwtSecret;
    }

    public void setJwtSecret(String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }

    public long getAccessTokenMinutes() {
        return accessTokenMinutes;
    }

    public void setAccessTokenMinutes(long accessTokenMinutes) {
        this.accessTokenMinutes = accessTokenMinutes;
    }
}
