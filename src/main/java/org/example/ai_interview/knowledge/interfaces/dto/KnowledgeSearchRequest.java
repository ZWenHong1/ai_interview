package org.example.ai_interview.knowledge.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

/*
 * 知识检索请求 DTO。
 */
public class KnowledgeSearchRequest {
    @NotBlank(message = "query 不能为空")
    private String query;
    @Positive(message = "topK 必须大于 0")
    private Integer topK = 5;
    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }
    public Integer getTopK() { return topK; }
    public void setTopK(Integer topK) { this.topK = topK; }
}
