package org.example.ai_interview.enterprise.interfaces.dto;

import jakarta.validation.constraints.NotBlank;

/*
 * 企业组织新增或更新请求 DTO。
 */
public class OrganizationUpsertRequest {
    @NotBlank(message = "orgCode 不能为空")
    private String orgCode;
    @NotBlank(message = "orgName 不能为空")
    private String orgName;
    @NotBlank(message = "status 不能为空")
    private String status;
    public String getOrgCode() { return orgCode; }
    public void setOrgCode(String orgCode) { this.orgCode = orgCode; }
    public String getOrgName() { return orgName; }
    public void setOrgName(String orgName) { this.orgName = orgName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
