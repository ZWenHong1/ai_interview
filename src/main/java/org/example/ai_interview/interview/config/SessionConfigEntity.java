package org.example.ai_interview.interview.config;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * 面试会话配置实体。
 *
 * CTO 视角：
 * 每个面试会话可以有独立的配置，如使用的 AI 模型、自定义 Prompt、评分维度等。
 * 这样可以支持不同岗位、不同级别的定制化面试。
 */
@Data
@TableName("interview_session_configs")
public class SessionConfigEntity {

    @TableId(type = IdType.AUTO)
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
