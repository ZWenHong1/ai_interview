package org.example.ai_interview.question.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/*
 * 题目标签创建/更新请求 DTO。
 */
@Data
public class QuestionTagUpsertRequest {
    @NotBlank(message = "标签编码不能为空")
    private String tagCode;

    @NotBlank(message = "标签名称不能为空")
    private String tagName;

    @NotBlank(message = "标签分组不能为空")
    private String tagGroup;
}
