package org.example.ai_interview.prompt.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/*
 * Prompt 模板创建/更新请求 DTO。
 */
@Data
public class PromptTemplateUpsertRequest {

    @NotBlank(message = "templateCode 不能为空")
    private String templateCode;

    @NotBlank(message = "templateName 不能为空")
    private String templateName;

    private String category;

    @NotBlank(message = "systemPrompt 不能为空")
    private String systemPrompt;

    @NotBlank(message = "userPromptTemplate 不能为空")
    private String userPromptTemplate;
}
