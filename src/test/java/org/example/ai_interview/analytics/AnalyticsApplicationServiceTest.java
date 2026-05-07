package org.example.ai_interview.analytics;

import org.example.ai_interview.analytics.application.AnalyticsApplicationService;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AnalyticsApplicationServiceTest {

    @Test
    void dashboard_shouldReturnAggregatedStats() {
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        when(jdbcTemplate.queryForObject(eq("SELECT COUNT(*) FROM interview_sessions"), eq(Integer.class))).thenReturn(10);
        when(jdbcTemplate.queryForObject(eq("SELECT COUNT(*) FROM interview_sessions WHERE status = 'ENDED'"), eq(Integer.class))).thenReturn(8);
        when(jdbcTemplate.queryForObject(eq("SELECT COUNT(*) FROM interview_reports"), eq(Integer.class))).thenReturn(7);
        when(jdbcTemplate.queryForObject(eq("SELECT COALESCE(AVG(overall_score), 0) FROM interview_reports"), eq(Double.class))).thenReturn(78.5);

        AnalyticsApplicationService service = new AnalyticsApplicationService(jdbcTemplate);
        Map<String, Object> result = service.dashboard();

        assertEquals(10, result.get("totalSessions"));
        assertEquals(8, result.get("completedSessions"));
        assertEquals(0.8, result.get("completionRate"));
        assertEquals(7, result.get("totalReports"));
        assertEquals(78.5, result.get("averageScore"));
    }

    @Test
    void sessionByTemplate_shouldQueryTemplateStats() {
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        when(jdbcTemplate.queryForList(anyString())).thenReturn(List.of(
                Map.of("templateCode", "java-mid", "templateName", "Java 中级", "sessionCount", 5, "reportCount", 4, "averageScore", 82.0)
        ));

        AnalyticsApplicationService service = new AnalyticsApplicationService(jdbcTemplate);
        List<Map<String, Object>> result = service.sessionByTemplate();

        assertEquals(1, result.size());
        assertEquals("java-mid", result.get(0).get("templateCode"));
    }

    @Test
    void dailyTrend_shouldQueryRecentDays() {
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        when(jdbcTemplate.queryForList(anyString())).thenReturn(List.of(
                Map.of("date", "2026-05-01", "sessionCount", 3, "completedCount", 2),
                Map.of("date", "2026-05-02", "sessionCount", 5, "completedCount", 4)
        ));

        AnalyticsApplicationService service = new AnalyticsApplicationService(jdbcTemplate);
        List<Map<String, Object>> result = service.dailyTrend();

        assertEquals(2, result.size());
    }
}
