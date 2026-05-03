package org.example.ai_interview.interview.config.dto;

import lombok.Data;

/*
 * 面试会话配置创建/更新请求 DTO。
 */
@Data
public class SessionConfigUpsertRequest {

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
}
