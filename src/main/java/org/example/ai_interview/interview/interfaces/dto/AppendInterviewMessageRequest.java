package org.example.ai_interview.interview.interfaces.dto;

import jakarta.validation.constraints.NotBlank;

/*
 * 追加面试消息请求 DTO。
 */
public class AppendInterviewMessageRequest {

    @NotBlank(message = "speaker 不能为空")
    private String speaker;

    @NotBlank(message = "content 不能为空")
    private String content;

    public String getSpeaker() { return speaker; }
    public void setSpeaker(String speaker) { this.speaker = speaker; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
