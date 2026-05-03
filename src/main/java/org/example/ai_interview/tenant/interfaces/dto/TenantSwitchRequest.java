package org.example.ai_interview.tenant.interfaces.dto;

import jakarta.validation.constraints.NotNull;

/*
 * 默认租户切换请求 DTO。
 */
public class TenantSwitchRequest {
    @NotNull(message = "tenantId 不能为空")
    private Long tenantId;
    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }
}
