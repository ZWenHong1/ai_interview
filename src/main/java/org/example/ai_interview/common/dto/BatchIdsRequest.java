package org.example.ai_interview.common.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/*
 * 批量 ID 请求 DTO。
 */
public class BatchIdsRequest {

    @NotEmpty(message = "ids 不能为空")
    private List<Long> ids;

    public List<Long> getIds() { return ids; }
    public void setIds(List<Long> ids) { this.ids = ids; }
}
