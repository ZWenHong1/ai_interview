package org.example.ai_interview.prompt.interfaces.dto;

import lombok.Data;

import java.time.LocalDateTime;

/*
 * Prompt 模板响应 DTO。
 */
@Data
public class PromptTemplateResponse {

    private Long id;
    private String templateCode;
    private String templateName;
    private String category;
    private String systemPrompt;
    private String userPromptTemplate;
    private Integer version;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
