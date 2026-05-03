package org.example.ai_interview.knowledge.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.util.List;

/*
 * 知识检索请求 DTO。
 */
public class KnowledgeSearchRequest {
    @NotBlank(message = "query 不能为空")
    private String query;
    @Positive(message = "topK 必须大于 0")
    private Integer topK = 5;
    private String templateCode;
    private String jobRole;
    private List<String> tags;
    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }
    public Integer getTopK() { return topK; }
    public void setTopK(Integer topK) { this.topK = topK; }
    public String getTemplateCode() { return templateCode; }
    public void setTemplateCode(String templateCode) { this.templateCode = templateCode; }
    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }
    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }
}
