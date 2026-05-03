package org.example.ai_interview.ai.infrastructure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/*
 * DeepSeek 配置属性。
 *
 * CTO 视角：
 * 密钥继续放环境变量，数据库只保存非敏感路由配置，职责边界保持清晰。
 */
@ConfigurationProperties(prefix = "app.ai.deepseek")
public class DeepSeekProperties {

    /*
     * DeepSeek API Key。
     */
    private String apiKey;

    /*
     * DeepSeek Base URL。
     *
     * 说明：
     * DeepSeek 官方文档当前提供 OpenAI 兼容地址 `https://api.deepseek.com`。
     */
    private String baseUrl = "https://api.deepseek.com";

    /*
     * DeepSeek 默认模型。
     *
     * 说明：
     * 按 2026-04-24 文档，优先使用 `deepseek-v4-flash`，避免使用将于 2026-07-24 下线的旧兼容模型名。
     */
    private String chatModel = "deepseek-v4-flash";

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
