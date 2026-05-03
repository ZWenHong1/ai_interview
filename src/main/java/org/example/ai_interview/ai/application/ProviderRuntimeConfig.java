package org.example.ai_interview.ai.application;

import java.util.Map;

/*
 * Provider 运行时配置。
 *
 * CTO 视角：
 * 这是路由层真正依赖的稳定模型，
 * 它屏蔽了数据库 Entity 和环境变量来源差异。
 */
public record ProviderRuntimeConfig(
        String providerCode,
        String providerName,
        String apiKey,
        String baseUrl,
        String modelName,
        boolean enabled,
        int priority,
        int maxAttempts,
        int timeoutSeconds,
        boolean logRequests,
        Map<String, Object> configMap
) {
}
