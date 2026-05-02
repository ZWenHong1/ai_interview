package org.example.ai_interview.interview.infrastructure;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

/*
 * 面试会话缓存仓储。
 *
 * CTO 视角：
 * Redis 不存储核心事实，只缓存高频访问状态和最近活跃会话，避免把 Redis 当主数据库。
 */
@Repository
public class InterviewSessionCacheRepository {

    /*
     * Redis 字符串模板。
     *
     * 说明：
     * 当前只缓存状态和值对象摘要，避免引入复杂序列化。
     */
    private final StringRedisTemplate stringRedisTemplate;

    /*
     * 构造缓存仓储。
     *
     * @param stringRedisTemplate Redis 字符串模板
     */
    public InterviewSessionCacheRepository(StringRedisTemplate stringRedisTemplate) {
        /* 保存 Redis 依赖。 */
        this.stringRedisTemplate = stringRedisTemplate;
    }

    /*
     * 缓存会话状态。
     *
     * @param sessionNo 会话编号
     * @param status 状态值
     */
    public void cacheStatus(String sessionNo, String status) {
        /* 使用固定 key 方案缓存会话状态，便于后续 WebSocket/SSE 快速读取。 */
        stringRedisTemplate.opsForValue().set("ai_interview:session_status:" + sessionNo, status);
    }

    /*
     * 读取缓存状态。
     *
     * @param sessionNo 会话编号
     * @return 状态值
     */
    public String getCachedStatus(String sessionNo) {
        /* 读取状态缓存；如果没有命中，返回 null，由 application 层决定是否回源数据库。 */
        return stringRedisTemplate.opsForValue().get("ai_interview:session_status:" + sessionNo);
    }
}
