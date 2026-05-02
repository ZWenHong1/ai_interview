package org.example.ai_interview.common.dto;

import java.util.List;

/*
 * 通用分页响应 DTO。
 */
public class PageResponse<T> {

    private long page;
    private long pageSize;
    private long total;
    private List<T> items;

    public long getPage() { return page; }
    public void setPage(long page) { this.page = page; }
    public long getPageSize() { return pageSize; }
    public void setPageSize(long pageSize) { this.pageSize = pageSize; }
    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public List<T> getItems() { return items; }
    public void setItems(List<T> items) { this.items = items; }
}
