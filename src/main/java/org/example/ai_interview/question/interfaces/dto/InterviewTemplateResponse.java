package org.example.ai_interview.question.interfaces.dto;

import java.time.LocalDateTime;

/*
 * 模板响应 DTO。
 */
public class InterviewTemplateResponse {
    private Long id;
    private String templateCode;
    private String templateName;
    private String jobRole;
    private String seniorityLevel;
    private String strategyJson;
    private String promptProfile;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTemplateCode() { return templateCode; }
    public void setTemplateCode(String templateCode) { this.templateCode = templateCode; }
    public String getTemplateName() { return templateName; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }
    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }
    public String getSeniorityLevel() { return seniorityLevel; }
    public void setSeniorityLevel(String seniorityLevel) { this.seniorityLevel = seniorityLevel; }
    public String getStrategyJson() { return strategyJson; }
    public void setStrategyJson(String strategyJson) { this.strategyJson = strategyJson; }
    public String getPromptProfile() { return promptProfile; }
    public void setPromptProfile(String promptProfile) { this.promptProfile = promptProfile; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
