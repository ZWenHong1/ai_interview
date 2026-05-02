package org.example.ai_interview.knowledge.interfaces.dto;

/*
 * 知识检索结果项 DTO。
 */
public class KnowledgeSearchResultItem {
    private String chunkCode;
    private String documentCode;
    private String title;
    private String chunkText;
    private Double score;
    public String getChunkCode() { return chunkCode; }
    public void setChunkCode(String chunkCode) { this.chunkCode = chunkCode; }
    public String getDocumentCode() { return documentCode; }
    public void setDocumentCode(String documentCode) { this.documentCode = documentCode; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getChunkText() { return chunkText; }
    public void setChunkText(String chunkText) { this.chunkText = chunkText; }
    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }
}
