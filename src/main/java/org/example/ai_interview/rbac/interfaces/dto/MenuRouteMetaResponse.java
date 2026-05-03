package org.example.ai_interview.rbac.interfaces.dto;

/*
 * 动态路由元信息 DTO。
 *
 * CTO 视角：
 * 前端路由 meta 需要稳定契约，不能直接把 Entity 原样暴露给前端。
 */
public class MenuRouteMetaResponse {
    private String title;
    private String icon;
    private Boolean hidden;
    private Boolean keepAlive;
    private Boolean alwaysShow;
    private String permissionCode;
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public Boolean getHidden() { return hidden; }
    public void setHidden(Boolean hidden) { this.hidden = hidden; }
    public Boolean getKeepAlive() { return keepAlive; }
    public void setKeepAlive(Boolean keepAlive) { this.keepAlive = keepAlive; }
    public Boolean getAlwaysShow() { return alwaysShow; }
    public void setAlwaysShow(Boolean alwaysShow) { this.alwaysShow = alwaysShow; }
    public String getPermissionCode() { return permissionCode; }
    public void setPermissionCode(String permissionCode) { this.permissionCode = permissionCode; }
}
