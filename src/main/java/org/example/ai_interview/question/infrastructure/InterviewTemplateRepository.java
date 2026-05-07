package org.example.ai_interview.question.infrastructure;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/*
 * 面试模板仓储。
 *
 * CTO 视角：
 * question 域的数据库访问应该收敛在 infrastructure 层，避免 application 层直接拼 SQL。
 */
@Repository
public class InterviewTemplateRepository {

    /*
     * JDBC 模板。
     *
     * 说明：
     * 当前阶段用 JdbcTemplate 保持实现直接、稳定，后续再按复杂度评估是否升级 ORM。
     */
    private final JdbcTemplate jdbcTemplate;

    /*
     * 构造模板仓储。
     *
     * @param jdbcTemplate JDBC 模板
     */
    public InterviewTemplateRepository(JdbcTemplate jdbcTemplate) {
        /* 保存数据库访问依赖。 */
        this.jdbcTemplate = jdbcTemplate;
    }

    /*
     * 查询模板列表。
     *
     * @return 模板目录
     */
    public List<Map<String, Object>> findAllActive() {
        /* 查询启用模板目录，按主键排序保证输出稳定。 */
        return jdbcTemplate.queryForList("""
                SELECT
                    template_code AS templateId,
                    template_name AS templateName,
                    job_role AS jobRole,
                    seniority_level AS seniorityLevel,
                    strategy_json AS strategyJson,
                    prompt_profile AS promptProfile,
                    status
                FROM interview_templates
                WHERE status = 'ACTIVE'
                ORDER BY id
                """);
    }
}
