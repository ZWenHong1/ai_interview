package org.example.ai_interview.tenant.application;

import java.util.List;

/*
 * 租户级 AI Provider 策略。
 *
 * CTO 视角：
 * 把数据库里的 JSON 配置先收敛成稳定模型，避免路由层直接理解 tenant_configs 的原始结构。
 */
public record TenantAiProviderPolicy(
        String primaryProviderCode,
        List<String> fallbackProviderCodes
) {
}
