package org.example.ai_interview.user.preference.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/*
 * 用户偏好实体。
 *
 * CTO 视角：
 * 保存候选人的默认面试配置，支持快速开始面试时自动填充。
 */
@Data
@TableName("user_preferences")
public class UserPreferenceEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long defaultTemplateId;
    private String defaultVoiceCode;
    private String defaultFollowUpStyle;
    private BigDecimal defaultSpeechRate;
    private String preferenceJson;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
