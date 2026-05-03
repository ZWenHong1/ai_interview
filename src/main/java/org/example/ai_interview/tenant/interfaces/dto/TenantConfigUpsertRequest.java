package org.example.ai_interview.tenant.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/*
 * 租户配置创建/更新请求 DTO。
 */
@Data
public class TenantConfigUpsertRequest {

    @NotBlank(message = "configCode 不能为空")
    private String configCode;

    @NotBlank(message = "configName 不能为空")
    private String configName;

    /* 配置值 JSON，支持结构化策略配置 */
    private String configValueJson;
}
