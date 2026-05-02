package org.example.ai_interview.rbac.interfaces.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/*
 * 角色权限绑定请求 DTO。
 */
public class RolePermissionAssignRequest {
    @NotEmpty(message = "permissionCodes 不能为空")
    private List<String> permissionCodes;
    public List<String> getPermissionCodes() { return permissionCodes; }
    public void setPermissionCodes(List<String> permissionCodes) { this.permissionCodes = permissionCodes; }
}
