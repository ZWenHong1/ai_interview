package org.example.ai_interview.rbac.interfaces.dto;

import jakarta.validation.constraints.NotBlank;

/*
 * 权限新增或更新请求 DTO。
 */
public class PermissionUpsertRequest {
    @NotBlank(message = "permissionCode 不能为空")
    private String permissionCode;
    @NotBlank(message = "permissionName 不能为空")
    private String permissionName;
    @NotBlank(message = "moduleCode 不能为空")
    private String moduleCode;
    private String descriptionText;
    @NotBlank(message = "status 不能为空")
    private String status;
    public String getPermissionCode() { return permissionCode; }
    public void setPermissionCode(String permissionCode) { this.permissionCode = permissionCode; }
    public String getPermissionName() { return permissionName; }
    public void setPermissionName(String permissionName) { this.permissionName = permissionName; }
    public String getModuleCode() { return moduleCode; }
    public void setModuleCode(String moduleCode) { this.moduleCode = moduleCode; }
    public String getDescriptionText() { return descriptionText; }
    public void setDescriptionText(String descriptionText) { this.descriptionText = descriptionText; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
