package org.example.ai_interview.ai.infrastructure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/*
 * Gemini 配置属性。
 *
 * CTO 视角：
 * Gemini 走独立协议适配，但敏感密钥仍然只从环境变量读取。
 */
@ConfigurationProperties(prefix = "app.ai.gemini")
public class GeminiProperties {

    /*
     * Gemini API Key。
     */
    private String apiKey;

    /*
     * Gemini Base URL。
     *
     * 说明：
     * 当前默认指向 Google Gemini 官方 REST 根地址。
     */
    private String baseUrl = "https://generativelanguage.googleapis.com/v1beta";

    /*
     * Gemini 默认模型。
     *
     * 说明：
     * 当前默认使用 `gemini-2.5-flash`，适合作为通用面试链路模型。
     */
    private String chatModel = "gemini-2.5-flash";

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
