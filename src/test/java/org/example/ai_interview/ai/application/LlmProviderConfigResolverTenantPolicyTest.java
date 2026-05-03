package org.example.ai_interview.ai.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.ai_interview.ai.domain.LlmProviderConfigEntity;
import org.example.ai_interview.ai.infrastructure.DeepSeekProperties;
import org.example.ai_interview.ai.infrastructure.GeminiProperties;
import org.example.ai_interview.ai.infrastructure.OpenAiProperties;
import org.example.ai_interview.ai.infrastructure.OpenAiResponseProperties;
import org.example.ai_interview.tenant.application.TenantAiProviderPolicy;
import org.example.ai_interview.tenant.application.TenantRuntimeConfigService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/*
 * Provider 租户策略解析测试。
 *
 * CTO 视角：
 * 多 Provider 只有在租户策略能影响最终路由顺序时，才算真正进入租户级运营能力。
 */
class LlmProviderConfigResolverTenantPolicyTest {

    /*
     * 当租户配置指定主 Provider 和降级链时，解析结果应该按租户顺序重排。
     */
    @Test
    void resolveEnabledProviders_shouldApplyTenantProviderPolicyOrdering() {
        /* 准备基础 Provider 配置。 */
        LlmProviderConfigEntity openAi = provider("openai", 100, "gpt-4.1-mini");
        LlmProviderConfigEntity openAiResponse = provider("openai-response", 110, "gpt-4.1-mini");
        LlmProviderConfigEntity gemini = provider("gemini", 120, "gemini-2.5-flash");

        /* 准备属性对象。 */
        OpenAiProperties openAiProperties = new OpenAiProperties();
        openAiProperties.setApiKey("openai-key");
        OpenAiResponseProperties openAiResponseProperties = new OpenAiResponseProperties();
        openAiResponseProperties.setApiKey("response-key");
        GeminiProperties geminiProperties = new GeminiProperties();
        geminiProperties.setApiKey("gemini-key");
        DeepSeekProperties deepSeekProperties = new DeepSeekProperties();

        /* 准备租户 Provider 策略桩。 */
        TenantRuntimeConfigService tenantRuntimeConfigService = mock(TenantRuntimeConfigService.class);
        when(tenantRuntimeConfigService.loadAiProviderPolicy()).thenReturn(
                new TenantAiProviderPolicy("gemini", List.of("openai-response", "openai"))
        );

        /* 构造解析器。 */
        LlmProviderConfigResolver resolver = new LlmProviderConfigResolver(
                () -> List.of(openAi, openAiResponse, gemini),
                openAiProperties,
                openAiResponseProperties,
                deepSeekProperties,
                geminiProperties,
                tenantRuntimeConfigService,
                new ObjectMapper()
        );

        /* 执行解析并断言顺序。 */
        List<ProviderRuntimeConfig> results = resolver.resolveEnabledProviders();
        assertEquals(List.of("gemini", "openai-response", "openai"), results.stream().map(ProviderRuntimeConfig::providerCode).toList());
    }

    /*
     * 构造最小 Provider 实体。
     *
     * @param providerCode Provider 编码
     * @param priority 默认优先级
     * @param model 默认模型
     * @return Provider 实体
     */
    private LlmProviderConfigEntity provider(String providerCode, int priority, String model) {
        /* 使用最小字段构造测试数据。 */
        LlmProviderConfigEntity entity = new LlmProviderConfigEntity();
        entity.setProviderCode(providerCode);
        entity.setProviderName(providerCode);
        entity.setPriority(priority);
        entity.setEnabled(1);
        entity.setDefaultModel(model);
        return entity;
    }
}
