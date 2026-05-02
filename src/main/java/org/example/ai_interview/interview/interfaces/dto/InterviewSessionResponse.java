package org.example.ai_interview.interview.interfaces.dto;

/*
 * 面试会话响应 DTO。
 *
 * CTO 视角：
 * 用于创建、开始、暂停、恢复、结束这类状态型接口返回，避免直接暴露内部 Map 结构。
 */
public class InterviewSessionResponse {

    private String sessionId;
    private String candidateId;
    private String templateId;
    private String status;
    private String createdAt;
    private String startedAt;
    private String resumedAt;
    private String pausedAt;
    private String endedAt;

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getCandidateId() { return candidateId; }
    public void setCandidateId(String candidateId) { this.candidateId = candidateId; }
    public String getTemplateId() { return templateId; }
    public void setTemplateId(String templateId) { this.templateId = templateId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getStartedAt() { return startedAt; }
    public void setStartedAt(String startedAt) { this.startedAt = startedAt; }
    public String getResumedAt() { return resumedAt; }
    public void setResumedAt(String resumedAt) { this.resumedAt = resumedAt; }
    public String getPausedAt() { return pausedAt; }
    public void setPausedAt(String pausedAt) { this.pausedAt = pausedAt; }
    public String getEndedAt() { return endedAt; }
    public void setEndedAt(String endedAt) { this.endedAt = endedAt; }
}
