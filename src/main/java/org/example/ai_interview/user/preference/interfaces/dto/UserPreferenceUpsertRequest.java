package org.example.ai_interview.user.preference.interfaces.dto;

import lombok.Data;

import java.math.BigDecimal;

/*
 * 用户偏好更新请求 DTO。
 */
@Data
public class UserPreferenceUpsertRequest {
    private Long defaultTemplateId;
    private String defaultVoiceCode;
    private String defaultFollowUpStyle;
    private BigDecimal defaultSpeechRate;
}
