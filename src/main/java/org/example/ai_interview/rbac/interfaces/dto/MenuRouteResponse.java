package org.example.ai_interview.rbac.interfaces.dto;

import java.util.ArrayList;
import java.util.List;

/*
 * 动态路由响应 DTO。
 */
public class MenuRouteResponse {
    private String path;
    private String name;
    private String component;
    private String redirect;
    private MenuRouteMetaResponse meta;
    private List<MenuRouteResponse> children = new ArrayList<>();
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getComponent() { return component; }
    public void setComponent(String component) { this.component = component; }
    public String getRedirect() { return redirect; }
    public void setRedirect(String redirect) { this.redirect = redirect; }
    public MenuRouteMetaResponse getMeta() { return meta; }
    public void setMeta(MenuRouteMetaResponse meta) { this.meta = meta; }
    public List<MenuRouteResponse> getChildren() { return children; }
    public void setChildren(List<MenuRouteResponse> children) { this.children = children; }
}
