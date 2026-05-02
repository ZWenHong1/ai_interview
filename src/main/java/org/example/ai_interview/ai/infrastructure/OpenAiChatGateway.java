package org.example.ai_interview.ai.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.ai_interview.ai.application.FollowUpGenerationContext;
import org.example.ai_interview.ai.application.InterviewAiGateway;
import org.example.ai_interview.ai.application.InterviewPromptFactory;
import org.example.ai_interview.ai.application.LlmProviderApplicationService;
import org.example.ai_interview.ai.application.ReportGenerationContext;
import org.example.ai_interview.ai.application.StructuredInterviewReport;
import org.example.ai_interview.common.error.BusinessException;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import reactor.core.publisher.Flux;

import java.time.Duration;

/*
 * 基于 Spring AI 的 OpenAI 网关实现。
 *
 * CTO 视角：
 * 这是当前项目唯一接触 Spring AI / OpenAI SDK 细节的地方。
 * 其他业务层只看到 InterviewAiGateway 抽象。
 */
@Component
public class OpenAiChatGateway implements InterviewAiGateway {

    /*
     * OpenAI 配置。
     *
     * 说明：
     * 包含 API Key、Base URL 和默认模型名。
     */
    private final OpenAiProperties openAiProperties;

    /*
     * Prompt 工厂。
     *
     * 说明：
     * 负责组装追问和报告的输入提示词。
     */
    private final InterviewPromptFactory interviewPromptFactory;

    /*
     * Provider 应用服务。
     *
     * 说明：
     * 负责解析配置表中的默认模型名。
     */
    private final LlmProviderApplicationService llmProviderApplicationService;

    /*
     * JSON 对象映射器。
     *
     * 说明：
     * 用于解析结构化报告 JSON。
     */
    private final ObjectMapper objectMapper;

    /*
     * Spring RestClient 构造器。
     *
     * 说明：
     * OpenAiApi 需要依赖它发起 HTTP 调用。
     */
    private final RestClient.Builder restClientBuilder;

    /*
     * 构造 OpenAI 网关。
     *
     * @param openAiProperties OpenAI 配置
     * @param interviewPromptFactory Prompt 工厂
     * @param objectMapper JSON 对象映射器
     * @param restClientBuilder RestClient 构造器
     */
    public OpenAiChatGateway(
            OpenAiProperties openAiProperties,
            InterviewPromptFactory interviewPromptFactory,
            LlmProviderApplicationService llmProviderApplicationService,
            ObjectMapper objectMapper,
            RestClient.Builder restClientBuilder
    ) {
        /* 保存 OpenAI 配置依赖。 */
        this.openAiProperties = openAiProperties;

        /* 保存 Prompt 工厂依赖。 */
        this.interviewPromptFactory = interviewPromptFactory;

        /* 保存 Provider 配置服务依赖。 */
        this.llmProviderApplicationService = llmProviderApplicationService;

        /* 保存 JSON 映射器依赖。 */
        this.objectMapper = objectMapper;

        /* 保存 RestClient 构造器依赖。 */
        this.restClientBuilder = restClientBuilder;
    }

    /*
     * 生成追问。
     *
     * @param context 追问上下文
     * @return 追问文本
     */
    @Override
    public String generateFollowUp(FollowUpGenerationContext context) {
        /* 获取可用的 ChatModel；如果没配置 API Key，会抛出业务异常。 */
        ChatModel chatModel = buildChatModel();

        /* 构造追问 Prompt。 */
        Prompt prompt = new Prompt(
                new SystemMessage(interviewPromptFactory.buildFollowUpSystemPrompt(context)),
                new UserMessage(interviewPromptFactory.buildFollowUpUserPrompt(context))
        );

        try {
            /* 调用模型并提取最终文本。 */
            ChatResponse response = chatModel.call(prompt);
            String content = response.getResult().getOutput().getText();

            /* 校验模型返回不能为空。 */
            if (!StringUtils.hasText(content)) {
                throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", "模型未返回有效追问内容", HttpStatus.SERVICE_UNAVAILABLE);
            }

            /* 返回清理后的追问文本。 */
            return content.trim();
        } catch (BusinessException exception) {
            /* 业务异常直接上抛。 */
            throw exception;
        } catch (Exception exception) {
            /* 统一包装上游模型调用异常。 */
            throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", "OpenAI 追问生成失败: " + exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    /*
     * 流式生成追问。
     *
     * @param context 追问上下文
     * @return 文本分片流
     */
    @Override
    public Flux<String> streamFollowUp(FollowUpGenerationContext context) {
        ChatModel chatModel = buildChatModel();

        Prompt prompt = new Prompt(
                new SystemMessage(interviewPromptFactory.buildFollowUpSystemPrompt(context)),
                new UserMessage(interviewPromptFactory.buildFollowUpUserPrompt(context))
        );

        try {
            return chatModel.stream(prompt)
                    .map(ChatResponse::getResult)
                    .filter(result -> result != null && result.getOutput() != null)
                    .map(result -> result.getOutput().getText())
                    .filter(StringUtils::hasText)
                    .timeout(Duration.ofSeconds(openAiProperties.getStreamTimeoutSeconds()))
                    .onErrorMap(exception -> new BusinessException(
                            "LLM_PROVIDER_UNAVAILABLE",
                            "OpenAI 流式追问生成失败: " + exception.getMessage(),
                            HttpStatus.SERVICE_UNAVAILABLE
                    ));
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", "OpenAI 流式追问生成失败: " + exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    /*
     * 生成结构化报告。
     *
     * @param context 报告上下文
     * @return 结构化报告
     */
    @Override
    public StructuredInterviewReport generateReport(ReportGenerationContext context) {
        /* 获取可用的 ChatModel；如果没配置 API Key，会抛出业务异常。 */
        ChatModel chatModel = buildChatModel();

        /* 构造报告 Prompt。 */
        Prompt prompt = new Prompt(
                new SystemMessage(interviewPromptFactory.buildReportSystemPrompt(context)),
                new UserMessage(interviewPromptFactory.buildReportUserPrompt(context))
        );

        try {
            /* 调用模型并读取 JSON 文本。 */
            ChatResponse response = chatModel.call(prompt);
            String content = response.getResult().getOutput().getText();

            /* 校验模型输出不能为空。 */
            if (!StringUtils.hasText(content)) {
                throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", "模型未返回结构化报告内容", HttpStatus.SERVICE_UNAVAILABLE);
            }

            /* 将 JSON 文本反序列化为结构化报告。 */
            return objectMapper.readValue(cleanJson(content), StructuredInterviewReport.class);
        } catch (BusinessException exception) {
            /* 业务异常直接上抛。 */
            throw exception;
        } catch (Exception exception) {
            /* 统一包装 JSON 解析或模型调用异常。 */
            throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", "OpenAI 报告生成失败: " + exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    /*
     * 构造可用的 ChatModel。
     *
     * @return ChatModel 实例
     */
    private ChatModel buildChatModel() {
        /* 没有 API Key 时，返回明确业务错误，而不是在启动阶段直接炸掉。 */
        if (!StringUtils.hasText(openAiProperties.getApiKey())) {
            throw new BusinessException("LLM_PROVIDER_UNAVAILABLE", "缺少 OPENAI_API_KEY，无法调用真实 OpenAI 模型", HttpStatus.SERVICE_UNAVAILABLE);
        }

        /* 构造 OpenAI API 客户端。 */
        OpenAiApi openAiApi = OpenAiApi.builder()
                .baseUrl(openAiProperties.getBaseUrl())
                .apiKey(openAiProperties.getApiKey())
                .restClientBuilder(restClientBuilder)
                .build();

        /* 构造基于 Spring AI 的 OpenAI ChatModel。 */
        return OpenAiChatModel.builder()
                .openAiApi(openAiApi)
                .defaultOptions(OpenAiChatOptions.builder()
                        .model(resolveModelName())
                        .temperature(0.2d)
                        .build())
                .build();
    }

    /*
     * 清理 JSON 外包裹。
     *
     * @param rawContent 模型原始内容
     * @return JSON 文本
     */
    private String cleanJson(String rawContent) {
        /* 去掉首尾空白。 */
        String content = rawContent.trim();

        /* 如果模型返回了 Markdown 代码块，剥离外层包裹。 */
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

    /*
     * 解析模型名。
     *
     * @return 模型名
     */
    private String resolveModelName() {
        /* 优先从 Provider 配置表读取默认模型名。 */
        Object modelName = llmProviderApplicationService.getProvider("openai").get("defaultModel");
        if (modelName != null && StringUtils.hasText(String.valueOf(modelName))) {
            return String.valueOf(modelName);
        }

        /* 配置表缺失时回退到环境配置。 */
        return openAiProperties.getChatModel();
    }
}
