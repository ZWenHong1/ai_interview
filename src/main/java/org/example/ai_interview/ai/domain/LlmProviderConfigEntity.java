package org.example.ai_interview.ai.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * LLM Provider 配置实体。
 */
@Data
@TableName("llm_provider_configs")
public class LlmProviderConfigEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String providerCode;
    private String providerName;
    private String baseUrl;
    private String defaultModel;
    private Integer enabled;
    private Integer priority;
    private String configJson;
    private Long tenantId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
