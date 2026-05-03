package org.example.ai_interview.knowledge.interfaces.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

/*
 * 知识文档导入请求 DTO。
 */
public class KnowledgeDocumentUpsertRequest {
    @NotBlank(message = "documentCode 不能为空")
    private String documentCode;
    @NotBlank(message = "documentType 不能为空")
    private String documentType;
    @NotBlank(message = "title 不能为空")
    private String title;
    private String sourceUri;
    private String templateCode;
    private String jobRole;
    private List<String> tags;
    @NotBlank(message = "content 不能为空")
    private String content;
    public String getDocumentCode() { return documentCode; }
    public void setDocumentCode(String documentCode) { this.documentCode = documentCode; }
    public String getDocumentType() { return documentType; }
    public void setDocumentType(String documentType) { this.documentType = documentType; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSourceUri() { return sourceUri; }
    public void setSourceUri(String sourceUri) { this.sourceUri = sourceUri; }
    public String getTemplateCode() { return templateCode; }
    public void setTemplateCode(String templateCode) { this.templateCode = templateCode; }
    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }
    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
