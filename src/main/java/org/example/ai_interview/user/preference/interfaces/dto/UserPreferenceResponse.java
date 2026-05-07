package org.example.ai_interview.user.preference.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;

/*
 * 用户偏好响应 DTO。
 */
@Data
public class UserPreferenceResponse {
    private Long id;
    private Long userId;
    private Long defaultTemplateId;
    private String defaultVoiceCode;
    private String defaultFollowUpStyle;
    private BigDecimal defaultSpeechRate;
}
