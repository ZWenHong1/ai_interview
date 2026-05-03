package org.example.ai_interview.ai.infrastructure;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.ai_interview.ai.application.FollowUpGenerationContext;
import org.example.ai_interview.ai.application.InterviewPromptFactory;
import org.example.ai_interview.ai.application.ProviderChatGateway;
import org.example.ai_interview.ai.application.ProviderHealthResult;
import org.example.ai_interview.ai.application.ProviderRuntimeConfig;
import org.example.ai_interview.ai.application.ReportGenerationContext;
import org.example.ai_interview.ai.application.StructuredInterviewReport;
import org.example.ai_interview.common.error.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * Gemini Provider 网关。
 *
 * CTO 视角：
 * Gemini 使用独立 REST/SSE 协议，因此单独隔离实现，避免污染 OpenAI 兼容通道。
 */
@Component
public class GeminiProviderChatGateway implements ProviderChatGateway {

    /*
     * 日志记录器。
     */
    private static final Logger log = LoggerFactory.getLogger(GeminiProviderChatGateway.class);

    /*
     * Prompt 工厂。
     */
    private final InterviewPromptFactory interviewPromptFactory;

    /*
     * JSON 映射器。
     */
    private final ObjectMapper objectMapper;

    /*
     * WebClient 构造器。
     */
    private final WebClient.Builder webClientBuilder;

    /*
     * 构造 Gemini 网关。
     *
     * @param interviewPromptFactory Prompt 工厂
     * @param objectMapper JSON 映射器
     * @param webClientBuilder WebClient 构造器
     */
    public GeminiProviderChatGateway(
            InterviewPromptFactory interviewPromptFactory,
            ObjectMapper objectMapper,
            WebClient.Builder webClientBuilder
    ) {
        /* 保存 Prompt 工厂依赖。 */
        this.interviewPromptFactory = interviewPromptFactory;

        /* 保存 JSON 映射器依赖。 */
        this.objectMapper = objectMapper;

        /* 保存 WebClient 构造器依赖。 */
        this.webClientBuilder = webClientBuilder;
    }

    @Override
    public boolean supports(String targetProviderCode) {
        /* 仅处理 gemini Provider。 */
        return "gemini".equalsIgnoreCase(targetProviderCode);
    }

    @Override
    public ProviderHealthResult checkHealth(ProviderRuntimeConfig providerRuntimeConfig) {
        /* 缺少 API Key 时直接视为不可用。 */
        if (!StringUtils.hasText(providerRuntimeConfig.apiKey())) {
            return ProviderHealthResult.unhealthy(
                    "missing api key",
                    new BusinessException(
                            "LLM_PROVIDER_UNAVAILABLE",
                            "缺少 GEMINI_API_KEY，无法调用真实 Gemini 模型",
                            HttpStatus.SERVICE_UNAVAILABLE
                    )
            );
        }

        /* Base URL 缺失则无法调用。 */
        if (!StringUtils.hasText(providerRuntimeConfig.baseUrl())) {
            return ProviderHealthResult.unhealthy("missing base url");
        }

        /* 模型名缺失则无法调用。 */
        if (!StringUtils.hasText(providerRuntimeConfig.modelName())) {
            return ProviderHealthResult.unhealthy("missing model");
        }

        /* 基础配置齐备，视为可用。 */
        return ProviderHealthResult.available();
    }

    @Override
    public String generateFollowUp(ProviderRuntimeConfig providerRuntimeConfig, FollowUpGenerationContext context) {
        /* 构造 Gemini 请求体。 */
        Map<String, Object> requestBody = buildGeminiRequest(
                interviewPromptFactory.buildFollowUpSystemPrompt(context),
                interviewPromptFactory.buildFollowUpUserPrompt(context)
        );

        try {
            /* 按配置输出请求摘要日志。 */
            if (providerRuntimeConfig.logRequests()) {
                log.info("ai.provider.request provider=gemini type=followup sessionId={} recentMessages={}",
                        context.sessionId(),
                        context.recentMessages().size());
            }

            /* 调用 Gemini 标准接口。 */
            String responseBody = buildWebClient(providerRuntimeConfig)
                    .post()
                    .uri("/models/{model}:generateContent", providerRuntimeConfig.modelName())
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(providerRuntimeConfig.timeoutSeconds()))
                    .block();

            /* 从响应中提取最终文本。 */
            String content = extractGeminiText(responseBody);
            if (!StringUtils.hasText(content)) {
                throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", "gemini 未返回有效追问内容", HttpStatus.SERVICE_UNAVAILABLE);
            }
            return content.trim();
        } catch (BusinessException exception) {
            /* 业务异常直接上抛。 */
            throw exception;
        } catch (Exception exception) {
            /* 统一包装底层异常。 */
            throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", "gemini 追问生成失败: " + exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    @Override
    public Flux<String> streamFollowUp(ProviderRuntimeConfig providerRuntimeConfig, FollowUpGenerationContext context) {
        /* 构造 Gemini 请求体。 */
        Map<String, Object> requestBody = buildGeminiRequest(
                interviewPromptFactory.buildFollowUpSystemPrompt(context),
                interviewPromptFactory.buildFollowUpUserPrompt(context)
        );

        /* 按配置输出流式请求摘要日志。 */
        if (providerRuntimeConfig.logRequests()) {
            log.info("ai.provider.request provider=gemini type=stream_followup sessionId={} recentMessages={}",
                    context.sessionId(),
                    context.recentMessages().size());
        }

        /* 调用 Gemini SSE 接口并逐块解析文本。 */
        return buildWebClient(providerRuntimeConfig)
                .post()
                .uri(uriBuilder -> uriBuilder
                        .path("/models/{model}:streamGenerateContent")
                        .queryParam("alt", "sse")
                        .build(providerRuntimeConfig.modelName()))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToFlux(new ParameterizedTypeReference<ServerSentEvent<String>>() {
                })
                .map(ServerSentEvent::data)
                .filter(StringUtils::hasText)
                .flatMap(this::extractGeminiTextChunks)
                .filter(StringUtils::hasText)
                .timeout(Duration.ofSeconds(providerRuntimeConfig.timeoutSeconds()))
                .doOnSubscribe(subscription -> log.info("ai.provider.stream.subscribe provider=gemini model={}",
                        providerRuntimeConfig.modelName()))
                .onErrorMap(exception -> exception instanceof BusinessException
                        ? exception
                        : new BusinessException(
                        "LLM_PROVIDER_UNAVAILABLE",
                        "gemini 流式追问生成失败: " + exception.getMessage(),
                        HttpStatus.SERVICE_UNAVAILABLE
                ));
    }

    @Override
    public StructuredInterviewReport generateReport(ProviderRuntimeConfig providerRuntimeConfig, ReportGenerationContext context) {
        /* 构造 Gemini 请求体。 */
        Map<String, Object> requestBody = buildGeminiRequest(
                interviewPromptFactory.buildReportSystemPrompt(context),
                interviewPromptFactory.buildReportUserPrompt(context)
        );

        try {
            /* 按配置输出报告请求摘要日志。 */
            if (providerRuntimeConfig.logRequests()) {
                log.info("ai.provider.request provider=gemini type=report sessionId={} messages={}",
                        context.sessionId(),
                        context.messages().size());
            }

            /* 调用 Gemini 标准接口。 */
            String responseBody = buildWebClient(providerRuntimeConfig)
                    .post()
                    .uri("/models/{model}:generateContent", providerRuntimeConfig.modelName())
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(providerRuntimeConfig.timeoutSeconds()))
                    .block();

            /* 解析最终文本并反序列化为结构化报告。 */
            String content = extractGeminiText(responseBody);
            if (!StringUtils.hasText(content)) {
                throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", "gemini 未返回结构化报告内容", HttpStatus.SERVICE_UNAVAILABLE);
            }
            return objectMapper.readValue(cleanJson(content), StructuredInterviewReport.class);
        } catch (BusinessException exception) {
            /* 业务异常直接上抛。 */
            throw exception;
        } catch (Exception exception) {
            /* 统一包装底层异常。 */
            throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", "gemini 报告生成失败: " + exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    /*
     * 构造 Gemini 请求体。
     *
     * @param systemPrompt 系统提示词
     * @param userPrompt 用户提示词
     * @return 请求体
     */
    private Map<String, Object> buildGeminiRequest(String systemPrompt, String userPrompt) {
        /* Gemini 官方 REST 文档支持 contents 列表输入。 */
        Map<String, Object> content = new LinkedHashMap<>();
        content.put("role", "user");
        content.put("parts", List.of(Map.of(
                "text",
                """
                System Instruction:
                %s

                User Request:
                %s
                """.formatted(systemPrompt, userPrompt)
        )));

        Map<String, Object> generationConfig = new LinkedHashMap<>();
        generationConfig.put("temperature", 0.2d);

        /* 返回 Gemini 标准请求结构。 */
        return Map.of(
                "contents", List.of(content),
                "generationConfig", generationConfig
        );
    }

    /*
     * 构造带鉴权头的 WebClient。
     *
     * @param providerRuntimeConfig Provider 运行时配置
     * @return WebClient
     */
    private WebClient buildWebClient(ProviderRuntimeConfig providerRuntimeConfig) {
        /* 为当前 Provider 构造独立 WebClient，避免不同厂商配置串扰。 */
        return webClientBuilder.clone()
                .baseUrl(providerRuntimeConfig.baseUrl())
                .defaultHeader("x-goog-api-key", providerRuntimeConfig.apiKey())
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    /*
     * 从 Gemini 标准响应中提取文本。
     *
     * @param responseBody 响应体
     * @return 最终文本
     */
    private String extractGeminiText(String responseBody) {
        try {
            /* 读取 candidates[0].content.parts[*].text。 */
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode parts = root.path("candidates").path(0).path("content").path("parts");
            StringBuilder builder = new StringBuilder();
            for (JsonNode part : parts) {
                if (part.has("text")) {
                    builder.append(part.path("text").asText());
                }
            }
            return builder.toString();
        } catch (Exception exception) {
            /* 解析失败时统一转换为业务异常。 */
            throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", "gemini 响应解析失败: " + exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    /*
     * 从 Gemini SSE 事件中提取文本分片。
     *
     * @param responseBody SSE 数据体
     * @return 文本分片流
     */
    private Flux<String> extractGeminiTextChunks(String responseBody) {
        try {
            /* 每个 SSE data 都是一个 GenerateContentResponse JSON。 */
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode parts = root.path("candidates").path(0).path("content").path("parts");
            return Flux.fromIterable(parts)
                    .map(item -> item.path("text").asText())
                    .filter(StringUtils::hasText);
        } catch (Exception exception) {
            /* SSE 片段解析失败时直接报业务错误。 */
            return Flux.error(new BusinessException("LLM_PROVIDER_UNAVAILABLE", "gemini 流响应解析失败: " + exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE));
        }
    }

    /*
     * 清理 JSON 包裹。
     *
     * @param rawContent 原始文本
     * @return JSON 文本
     */
    private String cleanJson(String rawContent) {
        /* 去掉首尾空白。 */
        String content = rawContent.trim();

        /* 如有 Markdown 代码块包裹则剥离。 */
        if (content.startsWith("```")) {
            int firstLineBreak = content.indexOf('\n');
            int lastFence = content.lastIndexOf("```");
            if (firstLineBreak > 0 && lastFence > firstLineBreak) {
                return content.substring(firstLineBreak + 1, lastFence).trim();
            }
        }

        /* 默认直接返回原始文本。 */
        return content;
    }
}
