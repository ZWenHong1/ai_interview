package org.example.ai_interview.interview.interfaces.dto;

import jakarta.validation.constraints.NotBlank;

/*
 * 创建面试会话请求 DTO。
 */
public class CreateInterviewSessionRequest {

    @NotBlank(message = "candidateId 不能为空")
    private String candidateId;

    @NotBlank(message = "templateId 不能为空")
    private String templateId;

    public String getCandidateId() { return candidateId; }
    public void setCandidateId(String candidateId) { this.candidateId = candidateId; }
    public String getTemplateId() { return templateId; }
    public void setTemplateId(String templateId) { this.templateId = templateId; }
}
