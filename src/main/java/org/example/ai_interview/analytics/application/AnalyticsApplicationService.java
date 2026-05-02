package org.example.ai_interview.analytics.application;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

/*
 * 数据分析应用服务。
 */
@Service
public class AnalyticsApplicationService {

    private final JdbcTemplate jdbcTemplate;

    public AnalyticsApplicationService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Map<String, Object> dashboard() {
        Integer totalSessions = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM interview_sessions", Integer.class);
        Integer completedSessions = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM interview_sessions WHERE status = 'ENDED'", Integer.class);
        Integer totalReports = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM interview_reports", Integer.class);
        Double averageScore = jdbcTemplate.queryForObject("SELECT COALESCE(AVG(overall_score), 0) FROM interview_reports", Double.class);
        return Map.of(
                "totalSessions", totalSessions == null ? 0 : totalSessions,
                "completedSessions", completedSessions == null ? 0 : completedSessions,
                "completionRate", (totalSessions == null || totalSessions == 0) ? 0.0 : ((completedSessions == null ? 0.0 : completedSessions.doubleValue()) / totalSessions),
                "totalReports", totalReports == null ? 0 : totalReports,
                "averageScore", averageScore == null ? 0.0 : averageScore
        );
    }
}
