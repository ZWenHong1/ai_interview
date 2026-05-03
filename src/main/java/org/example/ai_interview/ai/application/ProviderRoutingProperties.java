package org.example.ai_interview.ai.application;

import org.springframework.boot.context.properties.ConfigurationProperties;

/*
 * Provider 路由默认配置。
 *
 * CTO 视角：
 * 当数据库未显式配置时，系统仍需要有稳定的默认重试和超时策略。
 */
@ConfigurationProperties(prefix = "app.ai.routing")
public class ProviderRoutingProperties {

    /*
     * 默认最大尝试次数。
     *
     * 说明：
     * 包含首轮请求本身，因此 2 表示“最多请求 2 次”。
     */
    private int defaultMaxAttempts = 2;

    /*
     * 默认超时时间，单位秒。
     *
     * 说明：
     * 用于数据库未配置 timeoutSeconds 时的兜底值。
     */
    private int defaultTimeoutSeconds = 120;

    public int getDefaultMaxAttempts() {
        return defaultMaxAttempts;
    }

    public void setDefaultMaxAttempts(int defaultMaxAttempts) {
        this.defaultMaxAttempts = defaultMaxAttempts;
    }

    public int getDefaultTimeoutSeconds() {
        return defaultTimeoutSeconds;
    }

    public void setDefaultTimeoutSeconds(int defaultTimeoutSeconds) {
        this.defaultTimeoutSeconds = defaultTimeoutSeconds;
    }
}
