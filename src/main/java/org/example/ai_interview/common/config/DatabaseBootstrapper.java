package org.example.ai_interview.common.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/*
 * 数据库启动引导器。
 *
 * CTO 视角：
 * 对已有正式库的兼容升级不应该依赖 schema.sql 的静态 ALTER，而应该在启动期做幂等检查和补齐。
 */
@Component
public class DatabaseBootstrapper implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseBootstrapper(JdbcTemplate jdbcTemplate) {
        /* 保存 JDBC 依赖。 */
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        /* 按需补齐用户表扩展列。 */
        ensureColumn("users", "username", "ALTER TABLE users ADD COLUMN username VARCHAR(64) NULL UNIQUE");
        ensureColumn("users", "password_hash", "ALTER TABLE users ADD COLUMN password_hash VARCHAR(255) NULL");
        ensureColumn("users", "organization_id", "ALTER TABLE users ADD COLUMN organization_id BIGINT NULL");
        ensureColumn("users", "tenant_id", "ALTER TABLE users ADD COLUMN tenant_id BIGINT NULL");
        ensureColumn("organizations", "tenant_id", "ALTER TABLE organizations ADD COLUMN tenant_id BIGINT NULL");

        /* 为业务表补齐 tenant_id，支持全域租户隔离 */
        ensureColumn("interview_templates", "tenant_id", "ALTER TABLE interview_templates ADD COLUMN tenant_id BIGINT NULL COMMENT '所属租户 ID'");
        ensureColumn("question_banks", "tenant_id", "ALTER TABLE question_banks ADD COLUMN tenant_id BIGINT NULL COMMENT '所属租户 ID'");
        ensureColumn("prompt_configs", "tenant_id", "ALTER TABLE prompt_configs ADD COLUMN tenant_id BIGINT NULL COMMENT '所属租户 ID'");
        ensureColumn("llm_provider_configs", "tenant_id", "ALTER TABLE llm_provider_configs ADD COLUMN tenant_id BIGINT NULL COMMENT '所属租户 ID'");
        ensureColumn("tts_voice_catalog", "tenant_id", "ALTER TABLE tts_voice_catalog ADD COLUMN tenant_id BIGINT NULL COMMENT '所属租户 ID'");
        ensureColumn("audit_logs", "tenant_id", "ALTER TABLE audit_logs ADD COLUMN tenant_id BIGINT NULL COMMENT '所属租户 ID'");
        ensureColumn("interview_sessions", "tenant_id", "ALTER TABLE interview_sessions ADD COLUMN tenant_id BIGINT NULL COMMENT '所属租户 ID'");
        ensureColumn("interview_messages", "tenant_id", "ALTER TABLE interview_messages ADD COLUMN tenant_id BIGINT NULL COMMENT '所属租户 ID'");
        ensureColumn("interview_reports", "tenant_id", "ALTER TABLE interview_reports ADD COLUMN tenant_id BIGINT NULL COMMENT '所属租户 ID'");
        ensureColumn("score_items", "tenant_id", "ALTER TABLE score_items ADD COLUMN tenant_id BIGINT NULL COMMENT '所属租户 ID'");

        /* 将历史用户数据的 username 回填为 external_id。 */
        jdbcTemplate.update("UPDATE users SET username = external_id WHERE username IS NULL");

        /* 确保默认管理员账号存在。 */
        Integer adminCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE username = 'admin'",
                Integer.class
        );
        if (adminCount == null || adminCount == 0) {
            jdbcTemplate.update("""
                    INSERT INTO users (external_id, display_name, username, password_hash, role, status, organization_id)
                    VALUES ('admin-001', '系统管理员', 'admin', '{noop}admin123', 'ADMIN', 'ACTIVE',
                            (SELECT id FROM organizations WHERE org_code = 'default-org' LIMIT 1))
                    """);
        }
    }

    private void ensureColumn(String tableName, String columnName, String alterSql) {
        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE()
                  AND TABLE_NAME = ?
                  AND COLUMN_NAME = ?
                """, Integer.class, tableName, columnName);

        if (count == null || count == 0) {
            jdbcTemplate.execute(alterSql);
        }
    }
}
