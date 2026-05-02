package org.example.ai_interview.ai.interfaces.dto;

import org.example.ai_interview.common.dto.AdminPageQuery;

/*
 * Prompt 分页查询 DTO。
 */
public class PromptConfigPageQuery extends AdminPageQuery {
    private String promptType;
    public String getPromptType() { return promptType; }
    public void setPromptType(String promptType) { this.promptType = promptType; }
}
