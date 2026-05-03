package org.example.ai_interview.ai.infrastructure;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/*
 * LLM Provider 仓储。
 *
 * CTO 视角：
 * Provider 目录是 AI 能力域的配置事实源，后续还会扩展到健康状态和优先级路由。
 */
@Repository
public class LlmProviderRepository {

    /*
     * JDBC 模板。
     *
     * 说明：
     * 当前通过简单 SQL 读取 Provider 目录。
     */
    private final JdbcTemplate jdbcTemplate;

    /*
     * 构造 Provider 仓储。
     *
     * @param jdbcTemplate JDBC 模板
     */
    public LlmProviderRepository(JdbcTemplate jdbcTemplate) {
        /* 保存 JDBC 依赖。 */
        this.jdbcTemplate = jdbcTemplate;
    }

    /*
     * 查询启用的 Provider 列表。
     *
     * @return Provider 列表
     */
    public List<Map<String, Object>> findEnabledProviders() {
        /* 只返回启用的 Provider，并按优先级排序。 */
        return jdbcTemplate.queryForList("""
                SELECT
                    provider_code AS providerCode,
                    provider_name AS providerName,
                    base_url AS baseUrl,
                    default_model AS defaultModel,
                    enabled,
                    priority
                FROM llm_provider_configs
                WHERE enabled = 1
                ORDER BY priority ASC, id ASC
                """);
    }

    /*
     * 通过编码查询 Provider 配置。
     *
     * @param providerCode Provider 编码
     * @return Provider 配置
     */
    public Map<String, Object> findProviderByCode(String providerCode) {
        /* 查询指定 Provider 配置，当前主要用于 OpenAI 模型名解析。 */
        return jdbcTemplate.queryForMap("""
                SELECT
                    provider_code AS providerCode,
                    provider_name AS providerName,
                    base_url AS baseUrl,
                    default_model AS defaultModel,
                    enabled,
                    priority
                FROM llm_provider_configs
                WHERE provider_code = ?
                """, providerCode);
    }
}
