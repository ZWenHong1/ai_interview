package org.example.ai_interview.speech.infrastructure;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/*
 * TTS 音色仓储。
 *
 * CTO 视角：
 * 语音目录必须由独立仓储维护，避免将音色配置散落在会话逻辑中。
 */
@Repository
public class TtsVoiceRepository {

    /*
     * JDBC 模板。
     *
     * 说明：
     * 当前用来读取音色目录配置。
     */
    private final JdbcTemplate jdbcTemplate;

    /*
     * 构造音色仓储。
     *
     * @param jdbcTemplate JDBC 模板
     */
    public TtsVoiceRepository(JdbcTemplate jdbcTemplate) {
        /* 保存数据库访问依赖。 */
        this.jdbcTemplate = jdbcTemplate;
    }

    /*
     * 查询启用音色列表。
     *
     * @return 音色列表
     */
    public List<Map<String, Object>> findEnabledVoices() {
        /* 查询启用音色目录，按主键排序保证前端列表稳定。 */
        return jdbcTemplate.queryForList("""
                SELECT
                    voice_code AS voiceCode,
                    voice_name AS voiceName,
                    provider_code AS providerCode,
                    locale,
                    gender,
                    accent,
                    enabled
                FROM tts_voice_catalog
                WHERE enabled = 1
                ORDER BY id
                """);
    }
}
