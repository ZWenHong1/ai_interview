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

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/*
 * OpenAI Responses API 网关。
 *
 * CTO 视角：
 * 这个适配器专门处理 OpenAI Responses 协议，
 * 避免把 Chat Completions 和 Responses 的差异混在同一个实现里。
 */
@Component
public class OpenAiResponsesProviderChatGateway implements ProviderChatGateway {

    /*
     * 日志记录器。
     */
    private static final Logger log = LoggerFactory.getLogger(OpenAiResponsesProviderChatGateway.class);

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
     * 构造 OpenAI Responses 网关。
     *
     * @param interviewPromptFactory Prompt 工厂
     * @param objectMapper JSON 映射器
     * @param webClientBuilder WebClient 构造器
     */
    public OpenAiResponsesProviderChatGateway(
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
        /* 仅处理 openai-response Provider。 */
        return "openai-response".equalsIgnoreCase(targetProviderCode);
    }

    @Override
    public ProviderHealthResult checkHealth(ProviderRuntimeConfig providerRuntimeConfig) {
        /* 缺少 API Key 时直接标记为不可用。 */
        if (!StringUtils.hasText(providerRuntimeConfig.apiKey())) {
            return ProviderHealthResult.unhealthy(
                    "missing api key",
                    new BusinessException(
                            "LLM_PROVIDER_UNAVAILABLE",
                            "缺少 OPENAI_RESPONSE_API_KEY，无法调用真实 OpenAI-Response 模型",
                            HttpStatus.SERVICE_UNAVAILABLE
                    )
            );
        }

        /* Base URL 缺失时无法调用。 */
        if (!StringUtils.hasText(providerRuntimeConfig.baseUrl())) {
            return ProviderHealthResult.unhealthy("missing base url");
        }

        /* 模型名缺失时无法调用。 */
        if (!StringUtils.hasText(providerRuntimeConfig.modelName())) {
            return ProviderHealthResult.unhealthy("missing model");
        }

        /* 基础配置齐备时视为可用。 */
        return ProviderHealthResult.available();
    }

    @Override
    public String generateFollowUp(ProviderRuntimeConfig providerRuntimeConfig, FollowUpGenerationContext context) {
        /* 组装 Responses 请求体。 */
        Map<String, Object> requestBody = buildResponsesRequest(
                providerRuntimeConfig,
                interviewPromptFactory.buildFollowUpSystemPrompt(context),
                interviewPromptFactory.buildFollowUpUserPrompt(context),
                false
        );

        try {
            /* 按配置输出请求摘要日志。 */
            if (providerRuntimeConfig.logRequests()) {
                log.info("ai.provider.request provider=openai-response type=followup sessionId={} recentMessages={}",
                        context.sessionId(),
                        context.recentMessages().size());
            }

            /* 调用 Responses 标准接口。 */
            String responseBody = buildWebClient(providerRuntimeConfig)
                    .post()
                    .uri("/responses")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(providerRuntimeConfig.timeoutSeconds()))
                    .block();

            /* 解析文本输出。 */
            String content = extractOutputText(responseBody);
            if (!StringUtils.hasText(content)) {
                throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", "openai-response 未返回有效追问内容", HttpStatus.SERVICE_UNAVAILABLE);
            }
            return content.trim();
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", "openai-response 追问生成失败: " + exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    @Override
    public Flux<String> streamFollowUp(ProviderRuntimeConfig providerRuntimeConfig, FollowUpGenerationContext context) {
        /* 组装 Responses 流式请求体。 */
        Map<String, Object> requestBody = buildResponsesRequest(
                providerRuntimeConfig,
                interviewPromptFactory.buildFollowUpSystemPrompt(context),
                interviewPromptFactory.buildFollowUpUserPrompt(context),
                true
        );

        /* 开启 Responses SSE 流。 */
        return buildWebClient(providerRuntimeConfig)
                .post()
                .uri("/responses")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToFlux(new ParameterizedTypeReference<ServerSentEvent<String>>() {
                })
                .map(ServerSentEvent::data)
                .filter(StringUtils::hasText)
                .flatMap(this::extractStreamDelta)
                .filter(StringUtils::hasText)
                .timeout(Duration.ofSeconds(providerRuntimeConfig.timeoutSeconds()))
                .doOnSubscribe(subscription -> {
                    if (providerRuntimeConfig.logRequests()) {
                        log.info("ai.provider.request provider=openai-response type=stream_followup sessionId={} recentMessages={}",
                                context.sessionId(),
                                context.recentMessages().size());
                    }
                })
                .onErrorMap(exception -> exception instanceof BusinessException
                        ? exception
                        : new BusinessException(
                        "LLM_PROVIDER_UNAVAILABLE",
                        "openai-response 流式追问生成失败: " + exception.getMessage(),
                        HttpStatus.SERVICE_UNAVAILABLE
                ));
    }

    @Override
    public StructuredInterviewReport generateReport(ProviderRuntimeConfig providerRuntimeConfig, ReportGenerationContext context) {
        /* 组装 Responses 报告请求体。 */
        Map<String, Object> requestBody = buildResponsesRequest(
                providerRuntimeConfig,
                interviewPromptFactory.buildReportSystemPrompt(context),
                interviewPromptFactory.buildReportUserPrompt(context),
                false
        );

        try {
            /* 按配置输出报告请求摘要日志。 */
            if (providerRuntimeConfig.logRequests()) {
                log.info("ai.provider.request provider=openai-response type=report sessionId={} messages={}",
                        context.sessionId(),
                        context.messages().size());
            }

            /* 调用 Responses 标准接口。 */
            String responseBody = buildWebClient(providerRuntimeConfig)
                    .post()
                    .uri("/responses")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(providerRuntimeConfig.timeoutSeconds()))
                    .block();

            /* 解析结构化报告文本。 */
            String content = extractOutputText(responseBody);
            if (!StringUtils.hasText(content)) {
                throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", "openai-response 未返回结构化报告内容", HttpStatus.SERVICE_UNAVAILABLE);
            }
            return objectMapper.readValue(cleanJson(content), StructuredInterviewReport.class);
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", "openai-response 报告生成失败: " + exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    /*
     * 构造 Responses 请求体。
     *
     * @param providerRuntimeConfig Provider 运行时配置
     * @param instructions 系统指令
     * @param input 用户输入
     * @param stream 是否流式
     * @return 请求体
     */
    private Map<String, Object> buildResponsesRequest(
            ProviderRuntimeConfig providerRuntimeConfig,
            String instructions,
            String input,
            boolean stream
    ) {
        /* 根据 OpenAI 官方 Responses API 组织请求结构。 */
        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", providerRuntimeConfig.modelName());
        requestBody.put("instructions", instructions);
        requestBody.put("input", input);
        requestBody.put("temperature", 0.2d);
        requestBody.put("stream", stream);
        return requestBody;
    }

    /*
     * 构造带 Bearer Token 的 WebClient。
     *
     * @param providerRuntimeConfig Provider 运行时配置
     * @return WebClient
     */
    private WebClient buildWebClient(ProviderRuntimeConfig providerRuntimeConfig) {
        /* 为当前 Provider 构造独立客户端，避免配置互相污染。 */
        return webClientBuilder.clone()
                .baseUrl(providerRuntimeConfig.baseUrl())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + providerRuntimeConfig.apiKey())
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    /*
     * 解析 Responses 标准输出文本。
     *
     * @param responseBody 响应体
     * @return 文本输出
     */
    private String extractOutputText(String responseBody) {
        try {
            /* 遍历 output.message.content[*].text 字段，兼容 SDK 之外的原始 JSON。 */
            JsonNode root = objectMapper.readTree(responseBody);
            StringBuilder builder = new StringBuilder();
            for (JsonNode outputItem : root.path("output")) {
                JsonNode contentItems = outputItem.path("content");
                for (JsonNode contentItem : contentItems) {
                    if (contentItem.has("text")) {
                        builder.append(contentItem.path("text").asText());
                    }
                }
            }
            return builder.toString();
        } catch (Exception exception) {
            throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", "openai-response 响应解析失败: " + exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    /*
     * 解析 Responses 流式增量事件。
     *
     * @param eventData SSE 数据
     * @return 文本增量流
     */
    private Flux<String> extractStreamDelta(String eventData) {
        try {
            /* 只消费 response.output_text.delta 事件。 */
            JsonNode root = objectMapper.readTree(eventData);
            String eventType = root.path("type").asText();
            if ("response.output_text.delta".equals(eventType)) {
                return Flux.just(root.path("delta").asText(""));
            }
            if ("response.output_text.done".equals(eventType)) {
                return Flux.empty();
            }
            if ("error".equals(eventType)) {
                return Flux.error(new BusinessException("LLM_PROVIDER_UNAVAILABLE", "openai-response 流式调用失败", HttpStatus.SERVICE_UNAVAILABLE));
            }
            return Flux.empty();
        } catch (Exception exception) {
            return Flux.error(new BusinessException("LLM_PROVIDER_UNAVAILABLE", "openai-response 流响应解析失败: " + exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE));
        }
    }

    /*
     * 清理 JSON 代码块包裹。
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
