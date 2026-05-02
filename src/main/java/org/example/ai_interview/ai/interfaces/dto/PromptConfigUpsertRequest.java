package org.example.ai_interview.ai.interfaces.dto;

import jakarta.validation.constraints.NotBlank;

/*
 * Prompt 配置新增或更新请求 DTO。
 */
public class PromptConfigUpsertRequest {
    @NotBlank(message = "promptCode 不能为空")
    private String promptCode;
    @NotBlank(message = "promptName 不能为空")
    private String promptName;
    @NotBlank(message = "promptType 不能为空")
    private String promptType;
    @NotBlank(message = "content 不能为空")
    private String content;
    @NotBlank(message = "status 不能为空")
    private String status;
    public String getPromptCode() { return promptCode; }
    public void setPromptCode(String promptCode) { this.promptCode = promptCode; }
    public String getPromptName() { return promptName; }
    public void setPromptName(String promptName) { this.promptName = promptName; }
    public String getPromptType() { return promptType; }
    public void setPromptType(String promptType) { this.promptType = promptType; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
