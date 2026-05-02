package org.example.ai_interview.rbac.interfaces.dto;

import jakarta.validation.constraints.NotBlank;

/*
 * 角色新增或更新请求 DTO。
 */
public class RoleUpsertRequest {
    @NotBlank(message = "roleCode 不能为空")
    private String roleCode;
    @NotBlank(message = "roleName 不能为空")
    private String roleName;
    private String descriptionText;
    @NotBlank(message = "status 不能为空")
    private String status;
    public String getRoleCode() { return roleCode; }
    public void setRoleCode(String roleCode) { this.roleCode = roleCode; }
    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }
    public String getDescriptionText() { return descriptionText; }
    public void setDescriptionText(String descriptionText) { this.descriptionText = descriptionText; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
