package org.example.ai_interview.analytics.interfaces;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.ai_interview.analytics.application.AnalyticsApplicationService;
import org.example.ai_interview.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/*
 * 数据分析接口。
 */
@Tag(name = "数据分析", description = "面试数据仪表盘和统计分析")
@RestController
public class AnalyticsController {

    private final AnalyticsApplicationService analyticsApplicationService;

    public AnalyticsController(AnalyticsApplicationService analyticsApplicationService) {
        this.analyticsApplicationService = analyticsApplicationService;
    }

    @Operation(summary = "仪表盘概览")
    @GetMapping("/api/v1/analytics/dashboard")
    public ApiResponse<Map<String, Object>> dashboard() {
        return ApiResponse.success(analyticsApplicationService.dashboard());
    }

    @Operation(summary = "按模板统计")
    @GetMapping("/api/v1/analytics/by-template")
    public ApiResponse<List<Map<String, Object>>> sessionByTemplate() {
        return ApiResponse.success(analyticsApplicationService.sessionByTemplate());
    }

    @Operation(summary = "按岗位统计")
    @GetMapping("/api/v1/analytics/by-job-role")
    public ApiResponse<List<Map<String, Object>>> sessionByJobRole() {
        return ApiResponse.success(analyticsApplicationService.sessionByJobRole());
    }

    @Operation(summary = "最近 7 天每日趋势")
    @GetMapping("/api/v1/analytics/daily-trend")
    public ApiResponse<List<Map<String, Object>>> dailyTrend() {
        return ApiResponse.success(analyticsApplicationService.dailyTrend());
    }

    @Operation(summary = "能力维度平均分分布")
    @GetMapping("/api/v1/analytics/score-dimensions")
    public ApiResponse<List<Map<String, Object>>> scoreDimensionDistribution() {
        return ApiResponse.success(analyticsApplicationService.scoreDimensionDistribution());
    }

    @Operation(summary = "能力等级分布")
    @GetMapping("/api/v1/analytics/level-distribution")
    public ApiResponse<List<Map<String, Object>>> levelDistribution() {
        return ApiResponse.success(analyticsApplicationService.levelDistribution());
    }

    @Operation(summary = "Top 10 活跃候选人")
    @GetMapping("/api/v1/analytics/top-candidates")
    public ApiResponse<List<Map<String, Object>>> topCandidates() {
        return ApiResponse.success(analyticsApplicationService.topCandidates());
    }

    @Operation(summary = "题目命中率统计")
    @GetMapping("/api/v1/analytics/question-hits")
    public ApiResponse<List<Map<String, Object>>> questionHitByDifficulty() {
        return ApiResponse.success(analyticsApplicationService.questionHitByDifficulty());
    }
}
