package org.example.ai_interview.tenant.interfaces.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/*
 * 租户绑定用户请求 DTO。
 */
public class TenantUserAssignRequest {
    @NotEmpty(message = "userIds 不能为空")
    private List<Long> userIds;
    @NotNull(message = "defaultUserId 不能为空")
    private Long defaultUserId;
    public List<Long> getUserIds() { return userIds; }
    public void setUserIds(List<Long> userIds) { this.userIds = userIds; }
    public Long getDefaultUserId() { return defaultUserId; }
    public void setDefaultUserId(Long defaultUserId) { this.defaultUserId = defaultUserId; }
}
