package org.example.ai_interview.ai.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/*
 * Provider 配置新增或更新请求 DTO。
 */
public class LlmProviderConfigUpsertRequest {
    @NotBlank(message = "providerCode 不能为空")
    private String providerCode;
    @NotBlank(message = "providerName 不能为空")
    private String providerName;
    private String baseUrl;
    @NotBlank(message = "defaultModel 不能为空")
    private String defaultModel;
    @NotNull(message = "enabled 不能为空")
    private Integer enabled;
    @NotNull(message = "priority 不能为空")
    private Integer priority;
    private String configJson;
    public String getProviderCode() { return providerCode; }
    public void setProviderCode(String providerCode) { this.providerCode = providerCode; }
    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getDefaultModel() { return defaultModel; }
    public void setDefaultModel(String defaultModel) { this.defaultModel = defaultModel; }
    public Integer getEnabled() { return enabled; }
    public void setEnabled(Integer enabled) { this.enabled = enabled; }
    public Integer getPriority() { return priority; }
    public void setPriority(Integer priority) { this.priority = priority; }
    public String getConfigJson() { return configJson; }
    public void setConfigJson(String configJson) { this.configJson = configJson; }
}
