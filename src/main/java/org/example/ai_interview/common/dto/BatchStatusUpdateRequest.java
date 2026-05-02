package org.example.ai_interview.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/*
 * 批量状态更新请求 DTO。
 */
public class BatchStatusUpdateRequest {

    @NotEmpty(message = "ids 不能为空")
    private List<Long> ids;

    @NotBlank(message = "status 不能为空")
    private String status;

    public List<Long> getIds() { return ids; }
    public void setIds(List<Long> ids) { this.ids = ids; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
