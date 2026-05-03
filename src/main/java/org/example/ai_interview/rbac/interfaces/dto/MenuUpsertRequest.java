package org.example.ai_interview.rbac.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/*
 * 菜单新增或更新请求 DTO。
 */
public class MenuUpsertRequest {
    @NotNull(message = "parentId 不能为空")
    private Long parentId;
    @NotBlank(message = "menuCode 不能为空")
    private String menuCode;
    @NotBlank(message = "menuName 不能为空")
    private String menuName;
    @NotBlank(message = "menuType 不能为空")
    private String menuType;
    @NotBlank(message = "routePath 不能为空")
    private String routePath;
    @NotBlank(message = "routeName 不能为空")
    private String routeName;
    private String componentPath;
    private String redirectPath;
    private String icon;
    private String permissionCode;
    @NotNull(message = "sortOrder 不能为空")
    private Integer sortOrder;
    @NotNull(message = "hidden 不能为空")
    private Integer hidden;
    @NotNull(message = "keepAlive 不能为空")
    private Integer keepAlive;
    @NotNull(message = "alwaysShow 不能为空")
    private Integer alwaysShow;
    @NotBlank(message = "status 不能为空")
    private String status;
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public String getMenuCode() { return menuCode; }
    public void setMenuCode(String menuCode) { this.menuCode = menuCode; }
    public String getMenuName() { return menuName; }
    public void setMenuName(String menuName) { this.menuName = menuName; }
    public String getMenuType() { return menuType; }
    public void setMenuType(String menuType) { this.menuType = menuType; }
    public String getRoutePath() { return routePath; }
    public void setRoutePath(String routePath) { this.routePath = routePath; }
    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }
    public String getComponentPath() { return componentPath; }
    public void setComponentPath(String componentPath) { this.componentPath = componentPath; }
    public String getRedirectPath() { return redirectPath; }
    public void setRedirectPath(String redirectPath) { this.redirectPath = redirectPath; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public String getPermissionCode() { return permissionCode; }
    public void setPermissionCode(String permissionCode) { this.permissionCode = permissionCode; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public Integer getHidden() { return hidden; }
    public void setHidden(Integer hidden) { this.hidden = hidden; }
    public Integer getKeepAlive() { return keepAlive; }
    public void setKeepAlive(Integer keepAlive) { this.keepAlive = keepAlive; }
    public Integer getAlwaysShow() { return alwaysShow; }
    public void setAlwaysShow(Integer alwaysShow) { this.alwaysShow = alwaysShow; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
