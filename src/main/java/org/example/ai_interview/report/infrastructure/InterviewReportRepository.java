package org.example.ai_interview.report.infrastructure;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/*
 * 面试报告仓储。
 *
 * CTO 视角：
 * 报告和评分项是独立事实集合，应该由 report 域统一负责持久化。
 */
@Repository
public class InterviewReportRepository {

    /*
     * JDBC 模板。
     *
     * 说明：
     * 当前负责读写 interview_reports 与 score_items。
     */
    private final JdbcTemplate jdbcTemplate;

    /*
     * 构造报告仓储。
     *
     * @param jdbcTemplate JDBC 模板
     */
    public InterviewReportRepository(JdbcTemplate jdbcTemplate) {
        /* 保存数据库访问依赖。 */
        this.jdbcTemplate = jdbcTemplate;
    }

    /*
     * 通过会话编号查询会话主键。
     *
     * @param sessionNo 会话编号
     * @return 会话主键
     */
    public long findSessionId(String sessionNo) {
        /* 查询会话主键；当前要求会话必须存在。 */
        return jdbcTemplate.queryForObject(
                "SELECT id FROM interview_sessions WHERE session_no = ?",
                Long.class,
                sessionNo
        );
    }

    /*
     * 查询报告详情。
     *
     * @param sessionNo 会话编号
     * @return 报告详情
     */
    public Optional<Map<String, Object>> findReportBySessionNo(String sessionNo) {
        /* 查询报告主信息；列表字段暂存为分隔字符串，应用层再转数组。 */
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT
                    r.id,
                    r.report_no AS reportId,
                    s.session_no AS sessionId,
                    r.overall_score AS overallScore,
                    r.overall_level AS overallLevel,
                    r.summary,
                    r.strengths_text AS strengthsText,
                    r.weaknesses_text AS weaknessesText,
                    r.markdown_report AS markdownReport,
                    r.generated_at AS generatedAt
                FROM interview_reports r
                JOIN interview_sessions s ON s.id = r.session_id
                WHERE s.session_no = ?
                """, sessionNo);

        /* 如果不存在报告，返回空值。 */
        if (rows.isEmpty()) {
            return Optional.empty();
        }

        /* 返回首条报告。 */
        return Optional.of(rows.get(0));
    }

    /*
     * 查询评分项。
     *
     * @param reportId 报告主键
     * @return 评分项列表
     */
    public List<Map<String, Object>> findScoreItems(long reportId) {
        /* 查询报告下的所有评分项。 */
        return jdbcTemplate.queryForList("""
                SELECT
                    dimension_code AS dimensionCode,
                    dimension_name AS dimensionName,
                    score,
                    evidence,
                    suggestion
                FROM score_items
                WHERE report_id = ?
                ORDER BY id
                """, reportId);
    }

    /*
     * 删除旧评分项。
     *
     * @param reportId 报告主键
     */
    public void deleteScoreItems(long reportId) {
        /* 重新生成报告前先删除旧评分项，保持结果一致。 */
        jdbcTemplate.update("DELETE FROM score_items WHERE report_id = ?", reportId);
    }

    /*
     * 删除旧报告。
     *
     * @param sessionId 会话主键
     */
    public void deleteReportBySessionId(long sessionId) {
        /* 如果报告需要重算，先删除旧报告主记录。 */
        List<Long> reportIds = jdbcTemplate.query(
                "SELECT id FROM interview_reports WHERE session_id = ?",
                (rs, rowNum) -> rs.getLong("id"),
                sessionId
        );

        /* 先删除评分项，再删除报告，保证外键完整性。 */
        for (Long reportId : reportIds) {
            deleteScoreItems(reportId);
        }
        jdbcTemplate.update("DELETE FROM interview_reports WHERE session_id = ?", sessionId);
    }

    /*
     * 插入报告主记录。
     *
     * @param reportNo 报告编号
     * @param sessionId 会话主键
     * @param overallScore 总分
     * @param overallLevel 等级
     * @param summary 总结
     * @param strengthsText 优势文本
     * @param weaknessesText 薄弱点文本
     * @param markdownReport Markdown 报告
     * @return 报告主键
     */
    public long insertReport(
            String reportNo,
            long sessionId,
            double overallScore,
            String overallLevel,
            String summary,
            String strengthsText,
            String weaknessesText,
            String markdownReport
    ) {
        /* 插入新报告主记录。 */
        jdbcTemplate.update("""
                INSERT INTO interview_reports
                (report_no, session_id, overall_score, overall_level, summary, strengths_text, weaknesses_text, markdown_report)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """, reportNo, sessionId, overallScore, overallLevel, summary, strengthsText, weaknessesText, markdownReport);

        /* 返回新报告主键。 */
        return jdbcTemplate.queryForObject(
                "SELECT id FROM interview_reports WHERE report_no = ?",
                Long.class,
                reportNo
        );
    }

    /*
     * 插入评分项。
     *
     * @param reportId 报告主键
     * @param dimensionCode 维度编码
     * @param dimensionName 维度名称
     * @param score 得分
     * @param evidence 证据
     * @param suggestion 建议
     */
    public void insertScoreItem(
            long reportId,
            String dimensionCode,
            String dimensionName,
            double score,
            String evidence,
            String suggestion
    ) {
        /* 插入单个评分维度。 */
        jdbcTemplate.update("""
                INSERT INTO score_items (report_id, dimension_code, dimension_name, score, evidence, suggestion)
                VALUES (?, ?, ?, ?, ?, ?)
                """, reportId, dimensionCode, dimensionName, score, evidence, suggestion);
    }
}
