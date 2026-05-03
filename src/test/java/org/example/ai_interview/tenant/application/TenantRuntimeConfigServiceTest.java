package org.example.ai_interview.tenant.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.ai_interview.common.security.SecurityUtils;
import org.example.ai_interview.tenant.domain.TenantConfigEntity;
import org.example.ai_interview.tenant.infrastructure.mapper.TenantConfigMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/*
 * 租户运行时配置服务测试。
 *
 * CTO 视角：
 * tenant_configs 只有真正进入运行时解析，租户化才不只是“表存在”，而是“策略真的生效”。
 */
class TenantRuntimeConfigServiceTest {

    /*
     * 测试结束后清理安全上下文。
     */
    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    /*
     * AI provider 策略应该按租户配置解析出主 Provider 和降级链。
     */
    @Test
    void loadAiProviderPolicy_shouldReadTenantConfig() {
        /* 准备租户上下文。 */
        SecurityContextHolder.getContext().setAuthentication(authenticationWithTenant(88L));

        /* 准备租户配置桩。 */
        TenantConfigMapper tenantConfigMapper = mock(TenantConfigMapper.class);
        TenantConfigEntity entity = new TenantConfigEntity();
        entity.setConfigCode("AI_PROVIDER_POLICY");
        entity.setStatus("ACTIVE");
        entity.setConfigValueJson("""
                {
                  "primaryProvider": "gemini",
                  "fallbackProviders": ["openai-response", "openai"]
                }
                """);
        when(tenantConfigMapper.selectOne(any())).thenReturn(entity);

        /* 构造运行时配置服务并执行。 */
        TenantRuntimeConfigService service = new TenantRuntimeConfigService(tenantConfigMapper, new ObjectMapper());
        TenantAiProviderPolicy policy = service.loadAiProviderPolicy();

        /* 断言租户策略已生效。 */
        assertEquals("gemini", policy.primaryProviderCode());
        assertEquals(List.of("openai-response", "openai"), policy.fallbackProviderCodes());
    }

    /*
     * RAG 开关应该能按租户配置关闭知识增强。
     */
    @Test
    void isTenantRagEnabled_shouldRespectTenantSwitch() {
        /* 准备租户上下文。 */
        SecurityContextHolder.getContext().setAuthentication(authenticationWithTenant(66L));

        /* 准备租户配置桩。 */
        TenantConfigMapper tenantConfigMapper = mock(TenantConfigMapper.class);
        TenantConfigEntity entity = new TenantConfigEntity();
        entity.setConfigCode("RAG_SWITCH");
        entity.setStatus("ACTIVE");
        entity.setConfigValueJson("""
                {
                  "enabled": false
                }
                """);
        when(tenantConfigMapper.selectOne(any())).thenReturn(entity);

        /* 构造运行时配置服务并断言关闭生效。 */
        TenantRuntimeConfigService service = new TenantRuntimeConfigService(tenantConfigMapper, new ObjectMapper());
        assertFalse(service.isTenantRagEnabled(true));
        assertFalse(service.isTenantRagEnabled(false));
    }

    /*
     * 构造带 tenantId 的认证上下文。
     *
     * @param tenantId 当前租户 ID
     * @return 认证对象
     */
    private UsernamePasswordAuthenticationToken authenticationWithTenant(Long tenantId) {
        /* 使用认证 details 模拟 JWT 过滤器写入的租户上下文。 */
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken("admin", null, List.of());
        authenticationToken.setDetails(Map.of("tenantId", tenantId));
        return authenticationToken;
    }
}
