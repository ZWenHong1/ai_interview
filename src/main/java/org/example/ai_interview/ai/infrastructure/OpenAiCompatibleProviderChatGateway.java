package org.example.ai_interview.ai.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.ai_interview.ai.application.FollowUpGenerationContext;
import org.example.ai_interview.ai.application.InterviewPromptFactory;
import org.example.ai_interview.ai.application.ProviderChatGateway;
import org.example.ai_interview.ai.application.ProviderConfigSupport;
import org.example.ai_interview.ai.application.ProviderHealthResult;
import org.example.ai_interview.ai.application.ProviderRuntimeConfig;
import org.example.ai_interview.ai.application.ReportGenerationContext;
import org.example.ai_interview.ai.application.StructuredInterviewReport;
import org.example.ai_interview.common.error.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/*
 * OpenAI 兼容协议 Provider 网关。
 *
 * CTO 视角：
 * OpenAI 和 DeepSeek 都可以走这条适配层，
 * 从而把协议复用和厂商差异控制在一个位置。
 */
@Component
public class OpenAiCompatibleProviderChatGateway implements ProviderChatGateway {

    /*
     * 日志记录器。
     */
    private static final Logger log = LoggerFactory.getLogger(OpenAiCompatibleProviderChatGateway.class);

    /*
     * 支持的 Provider 编码集合。
     */
    private static final Set<String> SUPPORTED_PROVIDERS = Set.of("openai", "deepseek");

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
     * 构造 OpenAI 兼容网关。
     *
     * @param interviewPromptFactory Prompt 工厂
     * @param objectMapper JSON 映射器
     */
    public OpenAiCompatibleProviderChatGateway(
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
        /* 当前适配器支持 OpenAI 和 DeepSeek。 */
        return targetProviderCode != null && SUPPORTED_PROVIDERS.contains(targetProviderCode.toLowerCase());
    }

    @Override
    public ProviderHealthResult checkHealth(ProviderRuntimeConfig providerRuntimeConfig) {
        /* 缺少 API Key 时直接标记为不可用。 */
        if (!StringUtils.hasText(providerRuntimeConfig.apiKey())) {
            String providerDisplayName = "openai".equalsIgnoreCase(providerRuntimeConfig.providerCode())
                    ? "OpenAI"
                    : providerRuntimeConfig.providerName();
            return ProviderHealthResult.unhealthy(
                    "missing api key",
                    new BusinessException(
                            "LLM_PROVIDER_UNAVAILABLE",
                            "缺少 " + providerRuntimeConfig.providerCode().toUpperCase() + "_API_KEY，无法调用真实 " + providerDisplayName + " 模型",
                            HttpStatus.SERVICE_UNAVAILABLE
                    )
            );
        }

        /* Base URL 缺失也无法发起真实调用。 */
        if (!StringUtils.hasText(providerRuntimeConfig.baseUrl())) {
            return ProviderHealthResult.unhealthy("missing base url");
        }

        /* 模型名缺失时也应视为不可用。 */
        if (!StringUtils.hasText(providerRuntimeConfig.modelName())) {
            return ProviderHealthResult.unhealthy("missing model");
        }

        /* 基础配置齐备时视为健康。 */
        return ProviderHealthResult.available();
    }

    @Override
    public String generateFollowUp(ProviderRuntimeConfig providerRuntimeConfig, FollowUpGenerationContext context) {
        if (ProviderConfigSupport.isXiaomiMimoCompatibleUrl(providerRuntimeConfig.baseUrl())) {
            return generateXiaomiMimoFollowUp(providerRuntimeConfig, context);
        }

        /* 构造追问 Prompt。 */
        Prompt prompt = new Prompt(
                new SystemMessage(interviewPromptFactory.buildFollowUpSystemPrompt(context)),
                new UserMessage(interviewPromptFactory.buildFollowUpUserPrompt(context))
        );

        try {
            /* 按配置输出请求摘要日志，避免直接打印完整候选人内容。 */
            if (providerRuntimeConfig.logRequests()) {
                log.info("ai.provider.request provider={} type=followup sessionId={} recentMessages={}",
                        providerRuntimeConfig.providerCode(),
                        context.sessionId(),
                        context.recentMessages().size());
            }

            /* 执行同步调用。 */
            ChatResponse response = buildChatModel(providerRuntimeConfig).call(prompt);
            String content = response.getResult().getOutput().getText();

            /* 校验输出不能为空。 */
            if (!StringUtils.hasText(content)) {
                throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", providerRuntimeConfig.providerCode() + " 未返回有效追问内容", HttpStatus.SERVICE_UNAVAILABLE);
            }

            /* 返回清理后的文本。 */
            return content.trim();
        } catch (BusinessException exception) {
            /* 业务异常直接上抛。 */
            throw exception;
        } catch (Exception exception) {
            /* 统一包装底层调用异常。 */
            throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", providerRuntimeConfig.providerCode() + " 追问生成失败: " + exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    @Override
    public Flux<String> streamFollowUp(ProviderRuntimeConfig providerRuntimeConfig, FollowUpGenerationContext context) {
        if (ProviderConfigSupport.isXiaomiMimoCompatibleUrl(providerRuntimeConfig.baseUrl())) {
            return streamXiaomiMimoFollowUp(providerRuntimeConfig, context);
        }

        /* 构造追问 Prompt。 */
        Prompt prompt = new Prompt(
                new SystemMessage(interviewPromptFactory.buildFollowUpSystemPrompt(context)),
                new UserMessage(interviewPromptFactory.buildFollowUpUserPrompt(context))
        );

        try {
            /* 按配置输出流式请求摘要。 */
            if (providerRuntimeConfig.logRequests()) {
                log.info("ai.provider.request provider={} type=stream_followup sessionId={} recentMessages={}",
                        providerRuntimeConfig.providerCode(),
                        context.sessionId(),
                        context.recentMessages().size());
            }

            /* 执行流式调用。 */
            return buildChatModel(providerRuntimeConfig).stream(prompt)
                    .map(ChatResponse::getResult)
                    .filter(result -> result != null && result.getOutput() != null)
                    .map(result -> result.getOutput().getText())
                    .filter(StringUtils::hasText)
                    .timeout(Duration.ofSeconds(providerRuntimeConfig.timeoutSeconds()))
                    .doOnSubscribe(subscription -> log.info("ai.provider.stream.subscribe provider={} model={}",
                            providerRuntimeConfig.providerCode(), providerRuntimeConfig.modelName()))
                    .onErrorMap(exception -> exception instanceof BusinessException
                            ? exception
                            : new BusinessException(
                            "LLM_PROVIDER_UNAVAILABLE",
                            providerRuntimeConfig.providerCode() + " 流式追问生成失败: " + exception.getMessage(),
                            HttpStatus.SERVICE_UNAVAILABLE
                    ));
        } catch (BusinessException exception) {
            /* 业务异常直接上抛。 */
            throw exception;
        } catch (Exception exception) {
            /* 创建流失败时统一包装。 */
            throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", providerRuntimeConfig.providerCode() + " 流式追问生成失败: " + exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    @Override
    public StructuredInterviewReport generateReport(ProviderRuntimeConfig providerRuntimeConfig, ReportGenerationContext context) {
        if (ProviderConfigSupport.isXiaomiMimoCompatibleUrl(providerRuntimeConfig.baseUrl())) {
            return generateXiaomiMimoReport(providerRuntimeConfig, context);
        }

        /* 构造报告 Prompt。 */
        Prompt prompt = new Prompt(
                new SystemMessage(interviewPromptFactory.buildReportSystemPrompt(context)),
                new UserMessage(interviewPromptFactory.buildReportUserPrompt(context))
        );

        try {
            /* 按配置输出报告请求摘要。 */
            if (providerRuntimeConfig.logRequests()) {
                log.info("ai.provider.request provider={} type=report sessionId={} messages={}",
                        providerRuntimeConfig.providerCode(),
                        context.sessionId(),
                        context.messages().size());
            }

            /* 执行同步调用。 */
            ChatResponse response = buildChatModel(providerRuntimeConfig).call(prompt);
            String content = response.getResult().getOutput().getText();

            /* 校验输出不能为空。 */
            if (!StringUtils.hasText(content)) {
                throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", providerRuntimeConfig.providerCode() + " 未返回结构化报告内容", HttpStatus.SERVICE_UNAVAILABLE);
            }

            /* 将 JSON 文本反序列化为结构化报告。 */
            return objectMapper.readValue(cleanJson(content), StructuredInterviewReport.class);
        } catch (BusinessException exception) {
            /* 业务异常直接上抛。 */
            throw exception;
        } catch (Exception exception) {
            /* 统一包装底层异常。 */
            throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", providerRuntimeConfig.providerCode() + " 报告生成失败: " + exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    /*
     * 构造 ChatModel。
     *
     * @param providerRuntimeConfig Provider 运行时配置
     * @return ChatModel 实例
     */
    private ChatModel buildChatModel(ProviderRuntimeConfig providerRuntimeConfig) {
        /* 构造 OpenAI 兼容 API 客户端。 */
        OpenAiApi openAiApi = OpenAiApi.builder()
                .baseUrl(providerRuntimeConfig.baseUrl())
                .apiKey(providerRuntimeConfig.apiKey())
                .restClientBuilder(buildRestClientBuilder(providerRuntimeConfig.timeoutSeconds()))
                .build();

        /* 构造基于 Spring AI 的 ChatModel。 */
        return OpenAiChatModel.builder()
                .openAiApi(openAiApi)
                .defaultOptions(OpenAiChatOptions.builder()
                        .model(providerRuntimeConfig.modelName())
                        .temperature(0.2d)
                        .build())
                .build();
    }

    /*
     * 构造带超时的 RestClient Builder。
     *
     * @param timeoutSeconds 超时时间
     * @return RestClient Builder
     */
    private RestClient.Builder buildRestClientBuilder(int timeoutSeconds) {
        /* 为当前 Provider 构造独立请求工厂，确保超时策略互不干扰。 */
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout((int) Duration.ofSeconds(timeoutSeconds).toMillis());
        requestFactory.setReadTimeout((int) Duration.ofSeconds(timeoutSeconds).toMillis());
        return RestClient.builder().requestFactory(requestFactory);
    }

    private String generateXiaomiMimoFollowUp(ProviderRuntimeConfig providerRuntimeConfig, FollowUpGenerationContext context) {
        Map<String, Object> requestBody = buildOpenAiCompatibleRequest(
                providerRuntimeConfig,
                interviewPromptFactory.buildFollowUpSystemPrompt(context),
                interviewPromptFactory.buildFollowUpUserPrompt(context),
                false
        );

        try {
            if (providerRuntimeConfig.logRequests()) {
                log.info("ai.provider.request provider={} type=followup_raw sessionId={} recentMessages={}",
                        providerRuntimeConfig.providerCode(),
                        context.sessionId(),
                        context.recentMessages().size());
            }

            String responseBody = buildRawWebClient(providerRuntimeConfig)
                    .post()
                    .uri(ProviderConfigSupport.resolveChatCompletionsUrl(providerRuntimeConfig.baseUrl()))
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(providerRuntimeConfig.timeoutSeconds()))
                    .block();

            String content = extractOpenAiCompatibleMessageText(responseBody);
            if (!StringUtils.hasText(content)) {
                throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", providerRuntimeConfig.providerCode() + " 未返回有效追问内容", HttpStatus.SERVICE_UNAVAILABLE);
            }
            return content.trim();
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", providerRuntimeConfig.providerCode() + " 追问生成失败: " + exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private Flux<String> streamXiaomiMimoFollowUp(ProviderRuntimeConfig providerRuntimeConfig, FollowUpGenerationContext context) {
        Map<String, Object> requestBody = buildOpenAiCompatibleRequest(
                providerRuntimeConfig,
                interviewPromptFactory.buildFollowUpSystemPrompt(context),
                interviewPromptFactory.buildFollowUpUserPrompt(context),
                true
        );

        if (providerRuntimeConfig.logRequests()) {
            log.info("ai.provider.request provider={} type=stream_followup_raw sessionId={} recentMessages={}",
                    providerRuntimeConfig.providerCode(),
                    context.sessionId(),
                    context.recentMessages().size());
        }

        return buildRawWebClient(providerRuntimeConfig)
                .post()
                .uri(ProviderConfigSupport.resolveChatCompletionsUrl(providerRuntimeConfig.baseUrl()))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToFlux(new ParameterizedTypeReference<org.springframework.http.codec.ServerSentEvent<String>>() {
                })
                .map(org.springframework.http.codec.ServerSentEvent::data)
                .filter(StringUtils::hasText)
                .flatMap(this::extractOpenAiCompatibleStreamDelta)
                .filter(StringUtils::hasText)
                .timeout(Duration.ofSeconds(providerRuntimeConfig.timeoutSeconds()))
                .doOnSubscribe(subscription -> log.info("ai.provider.stream.subscribe provider={} model={}",
                        providerRuntimeConfig.providerCode(), providerRuntimeConfig.modelName()))
                .onErrorMap(exception -> exception instanceof BusinessException
                        ? exception
                        : new BusinessException(
                        "LLM_PROVIDER_UNAVAILABLE",
                        providerRuntimeConfig.providerCode() + " 流式追问生成失败: " + exception.getMessage(),
                        HttpStatus.SERVICE_UNAVAILABLE
                ));
    }

    private StructuredInterviewReport generateXiaomiMimoReport(ProviderRuntimeConfig providerRuntimeConfig, ReportGenerationContext context) {
        Map<String, Object> requestBody = buildOpenAiCompatibleRequest(
                providerRuntimeConfig,
                interviewPromptFactory.buildReportSystemPrompt(context),
                interviewPromptFactory.buildReportUserPrompt(context),
                false
        );

        try {
            if (providerRuntimeConfig.logRequests()) {
                log.info("ai.provider.request provider={} type=report_raw sessionId={} messages={}",
                        providerRuntimeConfig.providerCode(),
                        context.sessionId(),
                        context.messages().size());
            }

            String responseBody = buildRawWebClient(providerRuntimeConfig)
                    .post()
                    .uri(ProviderConfigSupport.resolveChatCompletionsUrl(providerRuntimeConfig.baseUrl()))
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(providerRuntimeConfig.timeoutSeconds()))
                    .block();

            String content = extractOpenAiCompatibleMessageText(responseBody);
            if (!StringUtils.hasText(content)) {
                throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", providerRuntimeConfig.providerCode() + " 未返回结构化报告内容", HttpStatus.SERVICE_UNAVAILABLE);
            }
            return objectMapper.readValue(cleanJson(content), StructuredInterviewReport.class);
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", providerRuntimeConfig.providerCode() + " 报告生成失败: " + exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private Map<String, Object> buildOpenAiCompatibleRequest(
            ProviderRuntimeConfig providerRuntimeConfig,
            String systemPrompt,
            String userPrompt,
            boolean stream
    ) {
        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", providerRuntimeConfig.modelName());
        requestBody.put("stream", stream);
        requestBody.put("temperature", 0.2d);
        requestBody.put("messages", java.util.List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userPrompt)
        ));
        return requestBody;
    }

    private WebClient buildRawWebClient(ProviderRuntimeConfig providerRuntimeConfig) {
        WebClient.Builder builder = webClientBuilder.clone()
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + providerRuntimeConfig.apiKey())
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
        if (ProviderConfigSupport.isXiaomiMimoCompatibleUrl(providerRuntimeConfig.baseUrl())) {
            builder.defaultHeader("api-key", providerRuntimeConfig.apiKey());
        }
        return builder.build();
    }

    private String extractOpenAiCompatibleMessageText(String responseBody) {
        try {
            com.fasterxml.jackson.databind.JsonNode root = objectMapper.readTree(responseBody);
            com.fasterxml.jackson.databind.JsonNode choices = root.path("choices");
            if (!choices.isArray() || choices.size() == 0) {
                return "";
            }
            com.fasterxml.jackson.databind.JsonNode message = choices.get(0).path("message");
            return preferredText(message.path("content"), message.path("reasoning_content"));
        } catch (Exception exception) {
            throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", "openai 兼容响应解析失败: " + exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private Flux<String> extractOpenAiCompatibleStreamDelta(String eventData) {
        try {
            if ("[DONE]".equals(eventData.trim())) {
                return Flux.empty();
            }
            com.fasterxml.jackson.databind.JsonNode root = objectMapper.readTree(eventData);
            com.fasterxml.jackson.databind.JsonNode choices = root.path("choices");
            if (!choices.isArray() || choices.size() == 0) {
                return Flux.empty();
            }
            com.fasterxml.jackson.databind.JsonNode delta = choices.get(0).path("delta");
            String text = preferredText(delta.path("content"), delta.path("reasoning_content"));
            return text.isBlank() ? Flux.empty() : Flux.just(text);
        } catch (Exception exception) {
            return Flux.error(new BusinessException("LLM_PROVIDER_UNAVAILABLE", "openai 兼容流响应解析失败: " + exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE));
        }
    }

    private String preferredText(com.fasterxml.jackson.databind.JsonNode primaryNode, com.fasterxml.jackson.databind.JsonNode fallbackNode) {
        String primaryText = readNodeText(primaryNode);
        return primaryText.isBlank() ? readNodeText(fallbackNode) : primaryText;
    }

    private String readNodeText(com.fasterxml.jackson.databind.JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return "";
        }
        if (node.isTextual()) {
            return node.asText("");
        }
        if (!node.isArray()) {
            return "";
        }
        java.util.List<String> parts = new ArrayList<>();
        for (com.fasterxml.jackson.databind.JsonNode item : node) {
            String text = item.isTextual() ? item.asText("") : item.path("text").asText("");
            if (!text.isBlank()) {
                parts.add(text);
            }
        }
        return String.join("", parts);
    }

    /*
     * 清理 JSON 代码块包裹。
     *
     * @param rawContent 模型原始内容
     * @return JSON 文本
     */
    private String cleanJson(String rawContent) {
        /* 去掉首尾空白。 */
        String content = rawContent.trim();

        /* 如果外层是 Markdown 代码块，则剥离后返回。 */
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
