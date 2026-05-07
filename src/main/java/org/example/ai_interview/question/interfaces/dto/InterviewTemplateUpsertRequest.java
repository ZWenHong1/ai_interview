package org.example.ai_interview.question.interfaces.dto;

import jakarta.validation.constraints.NotBlank;

/*
 * 模板新增或更新请求 DTO。
 */
public class InterviewTemplateUpsertRequest {
    @NotBlank(message = "templateCode 不能为空")
    private String templateCode;
    @NotBlank(message = "templateName 不能为空")
    private String templateName;
    @NotBlank(message = "jobRole 不能为空")
    private String jobRole;
    @NotBlank(message = "seniorityLevel 不能为空")
    private String seniorityLevel;
    @NotBlank(message = "promptProfile 不能为空")
    private String promptProfile;
    private String strategyJson;
    @NotBlank(message = "status 不能为空")
    private String status;
    public String getTemplateCode() { return templateCode; }
    public void setTemplateCode(String templateCode) { this.templateCode = templateCode; }
    public String getTemplateName() { return templateName; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }
    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }
    public String getSeniorityLevel() { return seniorityLevel; }
    public void setSeniorityLevel(String seniorityLevel) { this.seniorityLevel = seniorityLevel; }
    public String getPromptProfile() { return promptProfile; }
    public void setPromptProfile(String promptProfile) { this.promptProfile = promptProfile; }
    public String getStrategyJson() { return strategyJson; }
    public void setStrategyJson(String strategyJson) { this.strategyJson = strategyJson; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
