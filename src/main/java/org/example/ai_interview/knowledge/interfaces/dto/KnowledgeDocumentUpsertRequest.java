package org.example.ai_interview.knowledge.interfaces.dto;

import jakarta.validation.constraints.NotBlank;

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
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
