package org.example.ai_interview.ai.infrastructure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/*
 * OpenAI Responses API 配置属性。
 *
 * CTO 视角：
 * Chat Completions 和 Responses 都属于 OpenAI 体系，但协议语义不同，配置独立更稳。
 */
@ConfigurationProperties(prefix = "app.ai.openai-response")
public class OpenAiResponseProperties {

    /*
     * OpenAI Responses API Key。
     *
     * 说明：
     * 默认与 OPENAI_API_KEY 共用，支持单独覆盖。
     */
    private String apiKey;

    /*
     * OpenAI Responses Base URL。
     */
    private String baseUrl = "https://api.openai.com/v1";

    /*
     * OpenAI Responses 默认模型。
     */
    private String chatModel = "gpt-4.1-mini";

    /*
     * 流式调用超时时间，单位秒。
     */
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
