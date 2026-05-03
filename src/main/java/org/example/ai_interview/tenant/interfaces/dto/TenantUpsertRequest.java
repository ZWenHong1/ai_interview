package org.example.ai_interview.tenant.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/*
 * 租户新增或更新请求 DTO。
 */
public class TenantUpsertRequest {
    @NotBlank(message = "tenantCode 不能为空")
    private String tenantCode;
    @NotBlank(message = "tenantName 不能为空")
    private String tenantName;
    @NotBlank(message = "packageName 不能为空")
    private String packageName;
    private String contactName;
    private String contactPhone;
    @NotBlank(message = "status 不能为空")
    private String status;
    @NotNull(message = "expiresAt 不能为空")
    private LocalDateTime expiresAt;
    public String getTenantCode() { return tenantCode; }
    public void setTenantCode(String tenantCode) { this.tenantCode = tenantCode; }
    public String getTenantName() { return tenantName; }
    public void setTenantName(String tenantName) { this.tenantName = tenantName; }
    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }
    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
}
