package org.example.ai_interview.history.interfaces.dto;

/*
 * 候选人历史记录项响应 DTO。
 */
public class InterviewHistoryItemResponse {

    private String sessionId;
    private String candidateId;
    private String templateId;
    private String templateName;
    private String status;
    private Object overallScore;
    private Object overallLevel;
    private Object createdAt;
    private Object endedAt;

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getCandidateId() { return candidateId; }
    public void setCandidateId(String candidateId) { this.candidateId = candidateId; }
    public String getTemplateId() { return templateId; }
    public void setTemplateId(String templateId) { this.templateId = templateId; }
    public String getTemplateName() { return templateName; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Object getOverallScore() { return overallScore; }
    public void setOverallScore(Object overallScore) { this.overallScore = overallScore; }
    public Object getOverallLevel() { return overallLevel; }
    public void setOverallLevel(Object overallLevel) { this.overallLevel = overallLevel; }
    public Object getCreatedAt() { return createdAt; }
    public void setCreatedAt(Object createdAt) { this.createdAt = createdAt; }
    public Object getEndedAt() { return endedAt; }
    public void setEndedAt(Object endedAt) { this.endedAt = endedAt; }
}
