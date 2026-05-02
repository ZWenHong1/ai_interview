package org.example.ai_interview.interview.interfaces.dto;

import jakarta.validation.constraints.NotBlank;

/*
 * 流式面试请求 DTO。
 *
 * CTO 视角：
 * 该请求用于“用户发言 + AI 实时流式回复”的组合用例。
 */
public class InterviewStreamRequest {

    @NotBlank(message = "content 不能为空")
    private String content;

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
