package org.example.ai_interview.report.interfaces;

import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.common.util.InterviewViewMapper;
import org.example.ai_interview.report.application.InterviewReportApplicationService;
import org.example.ai_interview.report.interfaces.dto.InterviewReportResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * 面试报告 REST 接口。
 *
 * CTO 视角：
 * 报告接口属于历史记录与报告域，不应该混在面试会话状态控制器中。
 */
@RestController
public class InterviewReportController {

    /*
     * 面试报告应用服务。
     *
     * 说明：
     * 当前提供演示报告，后续接入结构化评分和 Markdown 生成。
     */
    private final InterviewReportApplicationService interviewReportApplicationService;

    /*
     * 构造报告接口。
     *
     * @param interviewReportApplicationService 面试报告应用服务
     */
    public InterviewReportController(InterviewReportApplicationService interviewReportApplicationService) {
        /* 保存应用服务依赖。 */
        this.interviewReportApplicationService = interviewReportApplicationService;
    }

    /*
     * 生成面试报告。
     *
     * @param sessionId 会话 ID
     * @return 统一响应
     */
    @PostMapping("/api/v1/interview-sessions/{sessionId}/report")
    public ApiResponse<InterviewReportResponse> generateReport(@PathVariable String sessionId) {
        /* 委托 report application 层生成报告。 */
        return ApiResponse.success(InterviewViewMapper.toReportResponse(interviewReportApplicationService.generateReport(sessionId)));
    }

    /*
     * 查询面试报告。
     *
     * @param sessionId 会话 ID
     * @return 统一响应
     */
    @GetMapping("/api/v1/interview-sessions/{sessionId}/report")
    public ApiResponse<InterviewReportResponse> reportDetail(@PathVariable String sessionId) {
        /* 委托 report application 层查询报告。 */
        return ApiResponse.success(InterviewViewMapper.toReportResponse(interviewReportApplicationService.reportDetail(sessionId)));
    }
}
