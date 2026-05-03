package org.example.ai_interview.prompt.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * Prompt 模板实体。
 *
 * CTO 视角：
 * Prompt 模板存储在数据库中，支持运营后台动态更新，无需重启服务。
 * 模板支持版本管理，方便回滚和 A/B 测试。
 */
@Data
@TableName("prompt_templates")
public class PromptTemplateEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String templateCode;
    private String templateName;
    private String category;
    private String systemPrompt;
    private String userPromptTemplate;
    private Integer version;
    private String status;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
