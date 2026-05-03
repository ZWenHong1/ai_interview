package org.example.ai_interview.prompt.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

/*
 * Prompt 模板渲染请求 DTO。
 */
@Data
public class PromptRenderRequest {

    @NotBlank(message = "templateCode 不能为空")
    private String templateCode;

    private Map<String, String> variables;
}
