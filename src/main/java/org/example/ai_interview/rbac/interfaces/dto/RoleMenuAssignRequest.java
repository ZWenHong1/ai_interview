package org.example.ai_interview.rbac.interfaces.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/*
 * 角色菜单绑定请求 DTO。
 */
public class RoleMenuAssignRequest {
    @NotEmpty(message = "menuCodes 不能为空")
    private List<String> menuCodes;
    public List<String> getMenuCodes() { return menuCodes; }
    public void setMenuCodes(List<String> menuCodes) { this.menuCodes = menuCodes; }
}
