package org.example.ai_interview.interview.infrastructure;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/*
 * 面试消息仓储。
 *
 * CTO 视角：
 * 所有问答消息都是报告和审计的事实来源，因此消息表必须独立仓储。
 */
@Repository
public class InterviewMessageRepository {

    /*
     * JDBC 模板。
     *
     * 说明：
     * 当前负责读写 interview_messages。
     */
    private final JdbcTemplate jdbcTemplate;

    /*
     * 构造消息仓储。
     *
     * @param jdbcTemplate JDBC 模板
     */
    public InterviewMessageRepository(JdbcTemplate jdbcTemplate) {
        /* 保存数据库访问依赖。 */
        this.jdbcTemplate = jdbcTemplate;
    }

    /*
     * 查询会话主键。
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
     * 查询当前最大消息序号。
     *
     * @param sessionId 会话主键
     * @return 当前最大消息序号
     */
    public int findNextSequenceNo(long sessionId) {
        /* 计算下一条消息序号，避免前端自己维护顺序。 */
        Integer nextValue = jdbcTemplate.queryForObject(
                "SELECT COALESCE(MAX(sequence_no), 0) + 1 FROM interview_messages WHERE session_id = ?",
                Integer.class,
                sessionId
        );
        return nextValue == null ? 1 : nextValue;
    }

    /*
     * 插入消息。
     *
     * @param messageNo 消息编号
     * @param sessionId 会话主键
     * @param sequenceNo 消息序号
     * @param speaker 说话人
     * @param content 正文
     * @param providerTraceId Provider 追踪 ID
     * @param latencyMs 响应耗时
     */
    public void insertMessage(
            String messageNo,
            long sessionId,
            int sequenceNo,
            String speaker,
            String content,
            String providerTraceId,
            Integer latencyMs
    ) {
        /* 插入一条新消息记录。 */
        jdbcTemplate.update("""
                INSERT INTO interview_messages
                (message_no, session_id, sequence_no, speaker, content, provider_trace_id, latency_ms)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """, messageNo, sessionId, sequenceNo, speaker, content, providerTraceId, latencyMs);
    }

    /*
     * 查询会话消息列表。
     *
     * @param sessionNo 会话编号
     * @return 消息列表
     */
    public List<Map<String, Object>> findMessagesBySessionNo(String sessionNo) {
        /* 按序号读取消息列表，保证前端回放顺序稳定。 */
        return jdbcTemplate.queryForList("""
                SELECT
                    m.message_no AS messageId,
                    m.sequence_no AS sequenceNo,
                    m.speaker,
                    m.content,
                    m.provider_trace_id AS providerTraceId,
                    m.latency_ms AS latencyMs,
                    m.created_at AS createdAt
                FROM interview_messages m
                JOIN interview_sessions s ON s.id = m.session_id
                WHERE s.session_no = ?
                ORDER BY m.sequence_no ASC
                """, sessionNo);
    }
}
