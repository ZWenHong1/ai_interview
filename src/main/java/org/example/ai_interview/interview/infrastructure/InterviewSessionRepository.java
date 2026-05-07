package org.example.ai_interview.interview.infrastructure;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/*
 * 面试会话仓储。
 *
 * CTO 视角：
 * 会话仓储负责 interview_sessions 和 users 的持久化协作，是面试主链路的数据库入口。
 */
@Repository
public class InterviewSessionRepository {

    /*
     * JDBC 模板。
     *
     * 说明：
     * 当前阶段直接使用 SQL，保持路径清晰和调试可控。
     */
    private final JdbcTemplate jdbcTemplate;

    /*
     * 构造会话仓储。
     *
     * @param jdbcTemplate JDBC 模板
     */
    public InterviewSessionRepository(JdbcTemplate jdbcTemplate) {
        /* 保存数据库访问依赖。 */
        this.jdbcTemplate = jdbcTemplate;
    }

    /*
     * 通过外部用户标识查询或创建候选人。
     *
     * @param externalId 外部用户标识
     * @return 用户主键
     */
    public long findOrCreateCandidate(String externalId) {
        /* 优先查询已有候选人，避免重复插入用户。 */
        List<Long> ids = jdbcTemplate.query(
                "SELECT id FROM users WHERE external_id = ?",
                (rs, rowNum) -> rs.getLong("id"),
                externalId
        );

        /* 如果已存在，直接返回。 */
        if (!ids.isEmpty()) {
            return ids.get(0);
        }

        /* 使用 KeyHolder 获取新插入用户的主键。 */
        KeyHolder keyHolder = new GeneratedKeyHolder();

        /* 创建候选人占位账号，展示名先使用外部 ID。 */
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO users (external_id, display_name, role, status) VALUES (?, ?, 'CANDIDATE', 'ACTIVE')",
                    Statement.RETURN_GENERATED_KEYS
            );
            statement.setString(1, externalId);
            statement.setString(2, externalId);
            return statement;
        }, keyHolder);

        /* 返回新用户主键。 */
        return keyHolder.getKey().longValue();
    }

    /*
     * 通过模板编码查询模板主键。
     *
     * @param templateCode 模板编码
     * @return 模板主键
     */
    public long findTemplateIdByCode(String templateCode) {
        /* 查询模板主键；当前要求模板必须存在。 */
        return jdbcTemplate.queryForObject(
                "SELECT id FROM interview_templates WHERE template_code = ?",
                Long.class,
                templateCode
        );
    }

    /*
     * 创建会话。
     *
     * @param sessionNo 会话编号
     * @param candidateId 候选人主键
     * @param templateId 模板主键
     */
    public void createSession(String sessionNo, long candidateId, long templateId) {
        /* 创建新的会话记录，初始状态为 CREATED。 */
        jdbcTemplate.update("""
                INSERT INTO interview_sessions (session_no, candidate_id, template_id, status)
                VALUES (?, ?, ?, 'CREATED')
                """, sessionNo, candidateId, templateId);
    }

    /*
     * 更新会话状态。
     *
     * @param sessionNo 会话编号
     * @param status 状态值
     * @param startedAt 开始时间
     * @param endedAt 结束时间
     */
    public void updateSessionStatus(String sessionNo, String status, Instant startedAt, Instant endedAt) {
        /* 更新会话状态和关键时间点。 */
        jdbcTemplate.update("""
                UPDATE interview_sessions
                SET status = ?, started_at = ?, ended_at = ?
                WHERE session_no = ?
                """,
                status,
                startedAt == null ? null : Timestamp.from(startedAt),
                endedAt == null ? null : Timestamp.from(endedAt),
                sessionNo
        );
    }

    /*
     * 查询会话详情。
     *
     * @param sessionNo 会话编号
     * @return 会话详情
     */
    public Optional<Map<String, Object>> findSessionSummary(String sessionNo) {
        /* 查询会话和模板基础信息，用于详情页和历史页。 */
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT
                    s.id,
                    s.session_no AS sessionId,
                    u.external_id AS candidateId,
                    t.template_code AS templateId,
                    t.template_name AS templateName,
                    t.job_role AS jobRole,
                    t.seniority_level AS seniorityLevel,
                    s.status,
                    s.created_at AS createdAt,
                    s.started_at AS startedAt,
                    s.ended_at AS endedAt
                FROM interview_sessions s
                JOIN users u ON u.id = s.candidate_id
                JOIN interview_templates t ON t.id = s.template_id
                WHERE s.session_no = ?
                """, sessionNo);

        /* 如果不存在会话，返回空值。 */
        if (rows.isEmpty()) {
            return Optional.empty();
        }

        /* 返回首条会话摘要。 */
        return Optional.of(rows.get(0));
    }

    /*
     * 查询候选人历史（分页）。
     *
     * @param candidateExternalId 外部候选人 ID
     * @param offset 偏移量
     * @param limit 每页大小
     * @return 历史记录
     */
    public List<Map<String, Object>> findCandidateHistory(String candidateExternalId, int offset, int limit) {
        /* 查询候选人历史，附带模板名称和报告摘要，支持分页。 */
        return jdbcTemplate.queryForList("""
                SELECT
                    s.session_no AS sessionId,
                    u.external_id AS candidateId,
                    t.template_code AS templateId,
                    t.template_name AS templateName,
                    s.status,
                    r.overall_score AS overallScore,
                    r.overall_level AS overallLevel,
                    s.created_at AS createdAt,
                    s.ended_at AS endedAt
                FROM interview_sessions s
                JOIN users u ON u.id = s.candidate_id
                JOIN interview_templates t ON t.id = s.template_id
                LEFT JOIN interview_reports r ON r.session_id = s.id
                WHERE u.external_id = ?
                ORDER BY s.created_at DESC
                LIMIT ? OFFSET ?
                """, candidateExternalId, limit, offset);
    }

    /*
     * 查询候选人历史总数。
     *
     * @param candidateExternalId 外部候选人 ID
     * @return 记录总数
     */
    public long countCandidateHistory(String candidateExternalId) {
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM interview_sessions s JOIN users u ON u.id = s.candidate_id WHERE u.external_id = ?",
                Long.class,
                candidateExternalId
        );
        return count == null ? 0L : count;
    }

    /*
     * 查询模板被会话引用次数。
     *
     * @param templateId 模板主键
     * @return 引用次数
     */
    public long findSessionCountByTemplateId(Long templateId) {
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM interview_sessions WHERE template_id = ?",
                Long.class,
                templateId
        );
        return count == null ? 0L : count;
    }

    /*
     * 查询候选人被会话引用次数。
     *
     * @param candidateId 候选人主键
     * @return 引用次数
     */
    public long findSessionCountByCandidateId(Long candidateId) {
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM interview_sessions WHERE candidate_id = ?",
                Long.class,
                candidateId
        );
        return count == null ? 0L : count;
    }
}
