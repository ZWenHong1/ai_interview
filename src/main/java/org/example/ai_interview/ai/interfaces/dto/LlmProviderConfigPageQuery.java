package org.example.ai_interview.ai.interfaces.dto;

import org.example.ai_interview.common.dto.AdminPageQuery;

/*
 * Provider 分页查询 DTO。
 */
public class LlmProviderConfigPageQuery extends AdminPageQuery {
    private String providerCode;
    public String getProviderCode() { return providerCode; }
    public void setProviderCode(String providerCode) { this.providerCode = providerCode; }
}
