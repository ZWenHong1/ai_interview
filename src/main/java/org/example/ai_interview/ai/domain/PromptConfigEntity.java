package org.example.ai_interview.ai.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * Prompt 配置实体。
 */
@Data
@TableName("prompt_configs")
public class PromptConfigEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String promptCode;
    private String promptName;
    private String promptType;
    private String content;
    private Long tenantId;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
