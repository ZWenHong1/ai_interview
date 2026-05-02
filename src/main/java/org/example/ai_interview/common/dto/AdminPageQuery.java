package org.example.ai_interview.common.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/*
 * 后台通用分页查询 DTO。
 *
 * CTO 视角：
 * 后台管理模块优先统一分页和筛选协议，避免每个模块各搞一套。
 */
public class AdminPageQuery {

    @Min(value = 1, message = "page 必须大于等于 1")
    private long page = 1;

    @Min(value = 1, message = "pageSize 必须大于等于 1")
    @Max(value = 200, message = "pageSize 不能超过 200")
    private long pageSize = 10;

    private String keyword;

    private String status;

    public long getPage() { return page; }
    public void setPage(long page) { this.page = page; }
    public long getPageSize() { return pageSize; }
    public void setPageSize(long pageSize) { this.pageSize = pageSize; }
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
