package org.example.ai_interview.user.interfaces.dto;

import org.example.ai_interview.common.dto.AdminPageQuery;

/*
 * 用户分页查询 DTO。
 */
public class UserPageQuery extends AdminPageQuery {

    private String roleCode;

    private Long organizationId;

    public String getRoleCode() { return roleCode; }
    public void setRoleCode(String roleCode) { this.roleCode = roleCode; }
    public Long getOrganizationId() { return organizationId; }
    public void setOrganizationId(Long organizationId) { this.organizationId = organizationId; }
}
