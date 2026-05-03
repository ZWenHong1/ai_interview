package org.example.ai_interview.tenant.interfaces.dto;

/*
 * 用户可访问租户响应 DTO。
 *
 * CTO 视角：
 * 登录用户看到的是“我能进哪些租户”，这和后台租户主数据管理是两套不同视图。
 */
public class TenantAccessResponse {
    private Long tenantId;
    private String tenantCode;
    private String tenantName;
    private String packageName;
    private String status;
    private Boolean isDefault;
    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }
    public String getTenantCode() { return tenantCode; }
    public void setTenantCode(String tenantCode) { this.tenantCode = tenantCode; }
    public String getTenantName() { return tenantName; }
    public void setTenantName(String tenantName) { this.tenantName = tenantName; }
    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Boolean getIsDefault() { return isDefault; }
    public void setIsDefault(Boolean isDefault) { this.isDefault = isDefault; }
}
