package org.example.ai_interview.interview.config.dto;

import lombok.Data;

import java.time.LocalDateTime;

/*
 * 面试会话配置响应 DTO。
 */
@Data
public class SessionConfigResponse {

    private Long id;
    private Long sessionId;
    private String providerCode;
    private String modelName;
    private String customSystemPrompt;
    private String customFollowUpPrompt;
    private Integer maxFollowUpCount;
    private Integer timeLimitMinutes;
    private String scoringDimensions;
    private Boolean enableTts;
    private Boolean enableAsr;
    private String ttsVoiceId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
