package org.example.ai_interview.analytics.interfaces;

import org.example.ai_interview.analytics.application.AnalyticsApplicationService;
import org.example.ai_interview.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/*
 * 数据分析接口。
 */
@RestController
public class AnalyticsController {

    private final AnalyticsApplicationService analyticsApplicationService;

    public AnalyticsController(AnalyticsApplicationService analyticsApplicationService) {
        this.analyticsApplicationService = analyticsApplicationService;
    }

    @GetMapping("/api/v1/analytics/dashboard")
    public ApiResponse<Map<String, Object>> dashboard() {
        return ApiResponse.success(analyticsApplicationService.dashboard());
    }
}
