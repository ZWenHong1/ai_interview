package org.example.ai_interview.ai.infrastructure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/*
 * OpenAI 配置属性。
 *
 * CTO 视角：
 * 将 API Key、Base URL、模型名收敛为显式配置对象，方便后续替换为配置中心。
 */
@ConfigurationProperties(prefix = "app.ai.openai")
public class OpenAiProperties {

    /*
     * OpenAI API Key。
     *
     * 说明：
     * 默认从环境变量 OPENAI_API_KEY 注入。
     */
    private String apiKey;

    /*
     * OpenAI Base URL。
     *
     * 说明：
     * 允许后续兼容代理服务或 OpenAI 兼容网关。
     */
    private String baseUrl = "https://api.openai.com/v1";

    /*
     * OpenAI Chat 模型名。
     *
     * 说明：
     * 当前默认用于追问与报告生成。
     */
    private String chatModel = "gpt-4.1-mini";

    /* 流式调用超时时间，单位秒。 */
    private long streamTimeoutSeconds = 120L;

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getChatModel() {
        return chatModel;
    }

    public void setChatModel(String chatModel) {
        this.chatModel = chatModel;
    }

    public long getStreamTimeoutSeconds() {
        return streamTimeoutSeconds;
    }

    public void setStreamTimeoutSeconds(long streamTimeoutSeconds) {
        this.streamTimeoutSeconds = streamTimeoutSeconds;
    }
}
