package org.example.ai_interview.analytics.application;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/*
 * 数据分析应用服务。
 *
 * CTO 视角：
 * 提供仪表盘概览、趋势分析、维度分析和候选人对比等数据洞察。
 */
@Service
public class AnalyticsApplicationService {

    private final JdbcTemplate jdbcTemplate;

    public AnalyticsApplicationService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /*
     * 仪表盘概览数据。
     */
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

    /*
     * 按模板统计面试次数和平均分。
     */
    public List<Map<String, Object>> sessionByTemplate() {
        return jdbcTemplate.queryForList("""
                SELECT
                    t.template_code AS templateCode,
                    t.template_name AS templateName,
                    COUNT(s.id) AS sessionCount,
                    COUNT(r.id) AS reportCount,
                    COALESCE(AVG(r.overall_score), 0) AS averageScore
                FROM interview_templates t
                LEFT JOIN interview_sessions s ON s.template_id = t.id
                LEFT JOIN interview_reports r ON r.session_id = s.id
                GROUP BY t.id, t.template_code, t.template_name
                ORDER BY sessionCount DESC
                """);
    }

    /*
     * 按岗位统计面试次数和平均分。
     */
    public List<Map<String, Object>> sessionByJobRole() {
        return jdbcTemplate.queryForList("""
                SELECT
                    t.job_role AS jobRole,
                    COUNT(s.id) AS sessionCount,
                    COUNT(r.id) AS reportCount,
                    COALESCE(AVG(r.overall_score), 0) AS averageScore
                FROM interview_templates t
                LEFT JOIN interview_sessions s ON s.template_id = t.id
                LEFT JOIN interview_reports r ON r.session_id = s.id
                GROUP BY t.job_role
                ORDER BY sessionCount DESC
                """);
    }

    /*
     * 最近 7 天每日面试趋势。
     */
    public List<Map<String, Object>> dailyTrend() {
        return jdbcTemplate.queryForList("""
                SELECT
                    DATE(s.created_at) AS date,
                    COUNT(s.id) AS sessionCount,
                    SUM(CASE WHEN s.status = 'ENDED' THEN 1 ELSE 0 END) AS completedCount
                FROM interview_sessions s
                WHERE s.created_at >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)
                GROUP BY DATE(s.created_at)
                ORDER BY date ASC
                """);
    }

    /*
     * 能力维度平均分分布。
     */
    public List<Map<String, Object>> scoreDimensionDistribution() {
        return jdbcTemplate.queryForList("""
                SELECT
                    si.dimension_code AS dimensionCode,
                    si.dimension_name AS dimensionName,
                    COUNT(si.id) AS sampleCount,
                    AVG(si.score) AS averageScore,
                    MIN(si.score) AS minScore,
                    MAX(si.score) AS maxScore
                FROM score_items si
                GROUP BY si.dimension_code, si.dimension_name
                ORDER BY averageScore DESC
                """);
    }

    /*
     * 能力等级分布统计。
     */
    public List<Map<String, Object>> levelDistribution() {
        return jdbcTemplate.queryForList("""
                SELECT
                    overall_level AS overallLevel,
                    COUNT(*) AS count,
                    AVG(overall_score) AS averageScore
                FROM interview_reports
                GROUP BY overall_level
                ORDER BY averageScore DESC
                """);
    }

    /*
     * Top 10 活跃候选人（按面试次数）。
     */
    public List<Map<String, Object>> topCandidates() {
        return jdbcTemplate.queryForList("""
                SELECT
                    u.external_id AS candidateId,
                    u.display_name AS displayName,
                    COUNT(s.id) AS sessionCount,
                    COUNT(r.id) AS reportCount,
                    COALESCE(AVG(r.overall_score), 0) AS averageScore
                FROM users u
                JOIN interview_sessions s ON s.candidate_id = u.id
                LEFT JOIN interview_reports r ON r.session_id = s.id
                WHERE u.role = 'CANDIDATE'
                GROUP BY u.id, u.external_id, u.display_name
                ORDER BY sessionCount DESC
                LIMIT 10
                """);
    }

    /*
     * 题目命中率统计（按难度）。
     */
    public List<Map<String, Object>> questionHitByDifficulty() {
        return jdbcTemplate.queryForList("""
                SELECT
                    q.difficulty,
                    COUNT(DISTINCT q.id) AS questionCount,
                    COUNT(m.id) AS hitCount
                FROM question_banks q
                LEFT JOIN interview_messages m ON m.question_id = q.id
                GROUP BY q.difficulty
                ORDER BY FIELD(q.difficulty, 'EASY', 'MEDIUM', 'HARD')
                """);
    }
}
