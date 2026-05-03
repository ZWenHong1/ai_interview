package org.example.ai_interview.rbac.interfaces.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/*
 * 菜单响应 DTO。
 */
public class MenuResponse {
    private Long id;
    private Long parentId;
    private String menuCode;
    private String menuName;
    private String menuType;
    private String routePath;
    private String routeName;
    private String componentPath;
    private String redirectPath;
    private String icon;
    private String permissionCode;
    private Integer sortOrder;
    private Integer hidden;
    private Integer keepAlive;
    private Integer alwaysShow;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<MenuResponse> children = new ArrayList<>();
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public List<MenuResponse> getChildren() { return children; }
    public void setChildren(List<MenuResponse> children) { this.children = children; }
}
