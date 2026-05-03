package org.example.ai_interview.ai.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.ai_interview.ai.domain.LlmProviderConfigEntity;
import org.example.ai_interview.ai.infrastructure.DeepSeekProperties;
import org.example.ai_interview.ai.infrastructure.GeminiProperties;
import org.example.ai_interview.ai.infrastructure.OpenAiProperties;
import org.example.ai_interview.ai.infrastructure.OpenAiResponseProperties;
import org.example.ai_interview.tenant.application.TenantRuntimeConfigService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

/*
 * Provider 配置解析测试。
 *
 * CTO 视角：
 * 运行时路由配置必须由稳定的解析层统一生成，避免路由编排代码直接理解数据库 JSON 细节。
 */
class LlmProviderConfigResolverTest {

    /*
     * 配置解析器应该正确合并数据库配置和环境默认值。
     */
    @Test
    void resolveEnabledProviders_shouldMergeDatabaseFieldsAndProviderDefaults() {
        /* 准备 OpenAI 默认配置。 */
        OpenAiProperties openAiProperties = new OpenAiProperties();
        openAiProperties.setApiKey("openai-key");
        openAiProperties.setBaseUrl("https://api.openai.com/v1");
        openAiProperties.setChatModel("gpt-4.1-mini");
        openAiProperties.setStreamTimeoutSeconds(120L);

        /* 准备 OpenAI Responses 默认配置。 */
        OpenAiResponseProperties openAiResponseProperties = new OpenAiResponseProperties();
        openAiResponseProperties.setApiKey("openai-response-key");
        openAiResponseProperties.setBaseUrl("https://api.openai.com/v1");
        openAiResponseProperties.setChatModel("gpt-4.1-mini");
        openAiResponseProperties.setStreamTimeoutSeconds(90L);

        /* 保留 DeepSeek 默认配置占位，避免影响现有扩展能力。 */
        DeepSeekProperties deepSeekProperties = new DeepSeekProperties();

        /* 准备 Gemini 默认配置。 */
        GeminiProperties geminiProperties = new GeminiProperties();
        geminiProperties.setApiKey("gemini-key");
        geminiProperties.setBaseUrl("https://generativelanguage.googleapis.com/v1beta");
        geminiProperties.setChatModel("gemini-2.5-flash");
        geminiProperties.setStreamTimeoutSeconds(60L);

        /* 准备数据库 Provider 配置。 */
        LlmProviderConfigEntity openAiEntity = new LlmProviderConfigEntity();
        openAiEntity.setProviderCode("openai");
        openAiEntity.setProviderName("OpenAI");
        openAiEntity.setDefaultModel("gpt-4.1");
        openAiEntity.setPriority(10);
        openAiEntity.setEnabled(1);
        openAiEntity.setBaseUrl("https://custom.openai.proxy/v1");
        openAiEntity.setConfigJson("""
                {
                  "maxAttempts": 3,
                  "timeoutSeconds": 45,
                  "logRequests": true
                }
                """);

        LlmProviderConfigEntity responseEntity = new LlmProviderConfigEntity();
        responseEntity.setProviderCode("openai-response");
        responseEntity.setProviderName("OpenAI-Response");
        responseEntity.setDefaultModel("gpt-4.1");
        responseEntity.setPriority(20);
        responseEntity.setEnabled(1);

        /* 构造解析器。 */
        TenantRuntimeConfigService tenantRuntimeConfigService = mock(TenantRuntimeConfigService.class);
        LlmProviderConfigResolver resolver = new LlmProviderConfigResolver(
                () -> List.of(openAiEntity, responseEntity),
                openAiProperties,
                openAiResponseProperties,
                deepSeekProperties,
                geminiProperties,
                tenantRuntimeConfigService,
                new ObjectMapper()
        );

        /* 执行配置解析。 */
        List<ProviderRuntimeConfig> results = resolver.resolveEnabledProviders();

        /* 断言 OpenAI 配置优先使用数据库覆盖值。 */
        assertEquals(2, results.size());
        assertEquals("openai", results.get(0).providerCode());
        assertEquals("https://custom.openai.proxy/v1", results.get(0).baseUrl());
        assertEquals("gpt-4.1", results.get(0).modelName());
        assertEquals(3, results.get(0).maxAttempts());
        assertEquals(45, results.get(0).timeoutSeconds());

        /* 断言 OpenAI Responses 配置自动回退到 Provider 默认值。 */
        assertEquals("openai-response", results.get(1).providerCode());
        assertEquals("https://api.openai.com/v1", results.get(1).baseUrl());
        assertEquals("gpt-4.1", results.get(1).modelName());
        assertEquals(2, results.get(1).maxAttempts());
        assertEquals(90, results.get(1).timeoutSeconds());
    }
}
