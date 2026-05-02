package org.example.ai_interview.history.interfaces.dto;

import java.util.List;

/*
 * 候选人历史分页响应 DTO。
 */
public class CandidateHistoryResponse {

    private long page;
    private long pageSize;
    private long total;
    private List<InterviewHistoryItemResponse> items;

    public long getPage() { return page; }
    public void setPage(long page) { this.page = page; }
    public long getPageSize() { return pageSize; }
    public void setPageSize(long pageSize) { this.pageSize = pageSize; }
    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public List<InterviewHistoryItemResponse> getItems() { return items; }
    public void setItems(List<InterviewHistoryItemResponse> items) { this.items = items; }
}
