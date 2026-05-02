package org.example.ai_interview.question.interfaces.dto;

import org.example.ai_interview.common.dto.AdminPageQuery;

/*
 * 题库分页查询 DTO。
 */
public class QuestionBankPageQuery extends AdminPageQuery {
    private String jobRole;
    private String difficulty;
    private String questionType;
    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public String getQuestionType() { return questionType; }
    public void setQuestionType(String questionType) { this.questionType = questionType; }
}
