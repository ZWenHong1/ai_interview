package org.example.ai_interview.question.interfaces.dto;

import org.example.ai_interview.common.dto.AdminPageQuery;

/*
 * 模板分页查询 DTO。
 */
public class InterviewTemplatePageQuery extends AdminPageQuery {
    private String jobRole;
    private String seniorityLevel;
    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }
    public String getSeniorityLevel() { return seniorityLevel; }
    public void setSeniorityLevel(String seniorityLevel) { this.seniorityLevel = seniorityLevel; }
}
