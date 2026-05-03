package org.example.ai_interview.tenant.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * 租户配置实体。
 *
 * CTO 视角：
 * tenant_configs 是租户级策略的核心载体。
 * config_code 作为稳定键，支撑 PROMPT_POLICY / KNOWLEDGE_POLICY / AI_PROVIDER_POLICY 等运行时策略。
 * config_value_json 允许保存结构化配置，避免为每个租户选项单独建表。
 */
@Data
@TableName("tenant_configs")
public class TenantConfigEntity {

    /* 主键 ID，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /* 租户 ID，关联 tenants 表，实现租户级配置隔离 */
    private Long tenantId;

    /* 配置编码，如 AI_PROVIDER_POLICY / PROMPT_POLICY / KNOWLEDGE_POLICY，作为配置的稳定键 */
    private String configCode;

    /* 配置名称，用于后台展示，方便运营人员理解配置用途 */
    private String configName;

    /* 配置值 JSON，结构化存储策略内容，支持灵活的策略配置 */
    private String configValueJson;

    /* 状态：ACTIVE 表示启用，DISABLED 表示禁用，支持配置发布和灰度控制 */
    private String status;

    /* 创建时间，用于审计和排序 */
    private LocalDateTime createdAt;

    /* 更新时间，用于审计和排序 */
    private LocalDateTime updatedAt;
}
