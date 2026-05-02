package org.example.ai_interview.interview.interfaces.dto;

import java.util.List;

/*
 * 面试详情响应 DTO。
 */
public class InterviewSessionDetailResponse {

    private String sessionId;
    private String candidateId;
    private String templateId;
    private String templateName;
    private String jobRole;
    private String seniorityLevel;
    private String status;
    private String createdAt;
    private String startedAt;
    private String endedAt;
    private List<InterviewMessageResponse> messages;

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getCandidateId() { return candidateId; }
    public void setCandidateId(String candidateId) { this.candidateId = candidateId; }
    public String getTemplateId() { return templateId; }
    public void setTemplateId(String templateId) { this.templateId = templateId; }
    public String getTemplateName() { return templateName; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }
    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }
    public String getSeniorityLevel() { return seniorityLevel; }
    public void setSeniorityLevel(String seniorityLevel) { this.seniorityLevel = seniorityLevel; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getStartedAt() { return startedAt; }
    public void setStartedAt(String startedAt) { this.startedAt = startedAt; }
    public String getEndedAt() { return endedAt; }
    public void setEndedAt(String endedAt) { this.endedAt = endedAt; }
    public List<InterviewMessageResponse> getMessages() { return messages; }
    public void setMessages(List<InterviewMessageResponse> messages) { this.messages = messages; }
}
