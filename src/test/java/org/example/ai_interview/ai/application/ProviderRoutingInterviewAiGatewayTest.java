package org.example.ai_interview.ai.application;

import org.example.ai_interview.common.error.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/*
 * Provider 路由网关测试。
 *
 * CTO 视角：
 * 这里验证的是 AI 能力层最关键的编排逻辑，而不是某个厂商 SDK 的细节。
 * 只要这些测试稳定，后续新增 Provider 时就能更安心地扩展。
 */
class ProviderRoutingInterviewAiGatewayTest {

    /*
     * 当高优先级 Provider 可用时，应该直接命中首选 Provider。
     */
    @Test
    void generateFollowUp_shouldUseHighestPriorityHealthyProvider() {
        /* 准备两个按优先级排序的 Provider 配置。 */
        ProviderRoutingProperties routingProperties = new ProviderRoutingProperties();
        ProviderRuntimeConfig primary = providerConfig("openai", 0, 2, "gpt-4.1-mini");
        ProviderRuntimeConfig secondary = providerConfig("openai-response", 1, 2, "gpt-4.1-mini");

        /* 准备路由依赖。 */
        FakeProviderConfigResolver resolver = new FakeProviderConfigResolver(List.of(primary, secondary));
        FakeProviderChatGateway openAiGateway = new FakeProviderChatGateway("openai", "openai-answer");
        FakeProviderChatGateway deepSeekGateway = new FakeProviderChatGateway("openai-response", "responses-answer");

        ProviderRoutingInterviewAiGateway gateway = new ProviderRoutingInterviewAiGateway(
                resolver,
                List.of(openAiGateway, deepSeekGateway),
                routingProperties
        );

        /* 执行追问生成。 */
        String result = gateway.generateFollowUp(followUpContext());

        /* 断言首选 Provider 被命中。 */
        assertEquals("openai-answer", result);
        assertEquals(1, openAiGateway.followUpInvocationCount.get());
        assertEquals(0, deepSeekGateway.followUpInvocationCount.get());
    }

    /*
     * 当首选 Provider 重试后仍失败时，应该自动降级到下一个 Provider。
     */
    @Test
    void generateFollowUp_shouldFallbackAfterRetryFailure() {
        /* 准备路由配置；首个 Provider 允许重试 2 次。 */
        ProviderRoutingProperties routingProperties = new ProviderRoutingProperties();
        ProviderRuntimeConfig primary = providerConfig("openai", 0, 2, "gpt-4.1-mini");
        ProviderRuntimeConfig secondary = providerConfig("openai-response", 1, 1, "gpt-4.1-mini");

        /* 第一个 Provider 固定失败，第二个 Provider 成功返回。 */
        FakeProviderConfigResolver resolver = new FakeProviderConfigResolver(List.of(primary, secondary));
        FakeProviderChatGateway openAiGateway = new FakeProviderChatGateway(
                "openai",
                new BusinessException("LLM_PROVIDER_UNAVAILABLE", "openai failed", HttpStatus.SERVICE_UNAVAILABLE)
        );
        FakeProviderChatGateway deepSeekGateway = new FakeProviderChatGateway("openai-response", "responses-answer");

        ProviderRoutingInterviewAiGateway gateway = new ProviderRoutingInterviewAiGateway(
                resolver,
                List.of(openAiGateway, deepSeekGateway),
                routingProperties
        );

        /* 执行追问生成。 */
        String result = gateway.generateFollowUp(followUpContext());

        /* 断言发生了重试和降级。 */
        assertEquals("responses-answer", result);
        assertEquals(2, openAiGateway.followUpInvocationCount.get());
        assertEquals(1, deepSeekGateway.followUpInvocationCount.get());
    }

    /*
     * 当所有 Provider 都不可用时，应该抛出统一业务异常。
     */
    @Test
    void generateFollowUp_shouldThrowBusinessExceptionWhenAllProvidersFail() {
        /* 准备两个都会失败的 Provider。 */
        ProviderRoutingProperties routingProperties = new ProviderRoutingProperties();
        ProviderRuntimeConfig primary = providerConfig("openai", 0, 1, "gpt-4.1-mini");
        ProviderRuntimeConfig secondary = providerConfig("gemini", 1, 1, "gemini-2.5-flash");

        FakeProviderConfigResolver resolver = new FakeProviderConfigResolver(List.of(primary, secondary));
        FakeProviderChatGateway openAiGateway = new FakeProviderChatGateway(
                "openai",
                new BusinessException("LLM_PROVIDER_UNAVAILABLE", "openai failed", HttpStatus.SERVICE_UNAVAILABLE)
        );
        FakeProviderChatGateway geminiGateway = new FakeProviderChatGateway(
                "gemini",
                new BusinessException("LLM_PROVIDER_UNAVAILABLE", "gemini failed", HttpStatus.SERVICE_UNAVAILABLE)
        );

        ProviderRoutingInterviewAiGateway gateway = new ProviderRoutingInterviewAiGateway(
                resolver,
                List.of(openAiGateway, geminiGateway),
                routingProperties
        );

        /* 断言最终抛出了统一错误。 */
        BusinessException exception = assertThrows(BusinessException.class, () -> gateway.generateFollowUp(followUpContext()));
        assertEquals("LLM_PROVIDER_UNAVAILABLE", exception.getCode());
    }

    /*
     * 当高优先级 Provider 不健康时，应该直接跳过并使用下一个 Provider。
     */
    @Test
    void generateFollowUp_shouldSkipUnhealthyProvider() {
        /* 准备路由配置和不健康的首选 Provider。 */
        ProviderRoutingProperties routingProperties = new ProviderRoutingProperties();
        ProviderRuntimeConfig primary = providerConfig("openai", 0, 1, "gpt-4.1-mini");
        ProviderRuntimeConfig secondary = providerConfig("openai-response", 1, 1, "gpt-4.1-mini");

        FakeProviderConfigResolver resolver = new FakeProviderConfigResolver(List.of(primary, secondary));
        FakeProviderChatGateway openAiGateway = new FakeProviderChatGateway("openai", "ignored-answer");
        openAiGateway.healthResult = ProviderHealthResult.unhealthy("missing api key");

        FakeProviderChatGateway deepSeekGateway = new FakeProviderChatGateway("openai-response", "responses-answer");

        ProviderRoutingInterviewAiGateway gateway = new ProviderRoutingInterviewAiGateway(
                resolver,
                List.of(openAiGateway, deepSeekGateway),
                routingProperties
        );

        /* 执行追问生成。 */
        String result = gateway.generateFollowUp(followUpContext());

        /* 断言首个 Provider 被跳过。 */
        assertEquals("responses-answer", result);
        assertEquals(0, openAiGateway.followUpInvocationCount.get());
        assertEquals(1, deepSeekGateway.followUpInvocationCount.get());
    }

    /*
     * 构造测试用追问上下文。
     *
     * @return 追问上下文
     */
    private FollowUpGenerationContext followUpContext() {
        /* 返回最小可用上下文，足够驱动路由测试。 */
        return new FollowUpGenerationContext(
                "session-001",
                "Java 后端面试",
                "Java Backend Engineer",
                "P6",
                List.of(Map.of("speaker", "CANDIDATE", "content", "我会先分析慢查询日志。")),
                List.of()
        );
    }

    /*
     * 构造测试用 Provider 配置。
     *
     * @param providerCode Provider 编码
     * @param priority 优先级
     * @param maxAttempts 最大尝试次数
     * @param model 模型名
     * @return Provider 运行时配置
     */
    private ProviderRuntimeConfig providerConfig(String providerCode, int priority, int maxAttempts, String model) {
        /* 使用 Map 作为扩展配置输入，模拟数据库 config_json 解析后的结果。 */
        return new ProviderRuntimeConfig(
                providerCode,
                providerCode,
                providerCode + "-key",
                "https://example.com",
                model,
                true,
                priority,
                maxAttempts,
                3,
                false,
                Map.of()
        );
    }

    /*
     * Provider 配置解析桩。
     */
    private static final class FakeProviderConfigResolver implements ProviderConfigResolver {

        private final List<ProviderRuntimeConfig> providerRuntimeConfigs;

        private FakeProviderConfigResolver(List<ProviderRuntimeConfig> providerRuntimeConfigs) {
            this.providerRuntimeConfigs = providerRuntimeConfigs;
        }

        @Override
        public List<ProviderRuntimeConfig> resolveEnabledProviders() {
            return providerRuntimeConfigs;
        }
    }

    /*
     * Provider 能力桩。
     */
    private static final class FakeProviderChatGateway implements ProviderChatGateway {

        private final String providerCode;
        private final String successAnswer;
        private final BusinessException failure;
        private ProviderHealthResult healthResult = ProviderHealthResult.available();
        private final AtomicInteger followUpInvocationCount = new AtomicInteger();

        private FakeProviderChatGateway(String providerCode, String successAnswer) {
            this.providerCode = providerCode;
            this.successAnswer = successAnswer;
            this.failure = null;
        }

        private FakeProviderChatGateway(String providerCode, BusinessException failure) {
            this.providerCode = providerCode;
            this.successAnswer = null;
            this.failure = failure;
        }

        @Override
        public boolean supports(String targetProviderCode) {
            return providerCode.equalsIgnoreCase(targetProviderCode);
        }

        @Override
        public ProviderHealthResult checkHealth(ProviderRuntimeConfig providerRuntimeConfig) {
            return healthResult;
        }

        @Override
        public String generateFollowUp(ProviderRuntimeConfig providerRuntimeConfig, FollowUpGenerationContext context) {
            followUpInvocationCount.incrementAndGet();
            if (failure != null) {
                throw failure;
            }
            return successAnswer;
        }

        @Override
        public Flux<String> streamFollowUp(ProviderRuntimeConfig providerRuntimeConfig, FollowUpGenerationContext context) {
            if (failure != null) {
                return Flux.error(failure);
            }
            return Flux.just(successAnswer);
        }

        @Override
        public StructuredInterviewReport generateReport(ProviderRuntimeConfig providerRuntimeConfig, ReportGenerationContext context) {
            throw new UnsupportedOperationException("not needed");
        }
    }
}
