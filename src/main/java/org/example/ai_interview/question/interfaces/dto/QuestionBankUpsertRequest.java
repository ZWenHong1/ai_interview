package org.example.ai_interview.question.interfaces.dto;

import jakarta.validation.constraints.NotBlank;

/*
 * 题库新增或更新请求 DTO。
 */
public class QuestionBankUpsertRequest {
    @NotBlank(message = "questionCode 不能为空")
    private String questionCode;
    @NotBlank(message = "jobRole 不能为空")
    private String jobRole;
    @NotBlank(message = "difficulty 不能为空")
    private String difficulty;
    @NotBlank(message = "questionType 不能为空")
    private String questionType;
    @NotBlank(message = "content 不能为空")
    private String content;
    private String referenceAnswer;
    @NotBlank(message = "status 不能为空")
    private String status;
    public String getQuestionCode() { return questionCode; }
    public void setQuestionCode(String questionCode) { this.questionCode = questionCode; }
    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public String getQuestionType() { return questionType; }
    public void setQuestionType(String questionType) { this.questionType = questionType; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getReferenceAnswer() { return referenceAnswer; }
    public void setReferenceAnswer(String referenceAnswer) { this.referenceAnswer = referenceAnswer; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
