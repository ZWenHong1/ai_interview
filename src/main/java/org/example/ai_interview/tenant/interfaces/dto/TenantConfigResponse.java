package org.example.ai_interview.tenant.interfaces.dto;

import lombok.Data;

import java.time.LocalDateTime;

/*
 * 租户配置响应 DTO。
 */
@Data
public class TenantConfigResponse {

    private Long id;
    private Long tenantId;
    private String configCode;
    private String configName;
    private String configValueJson;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
