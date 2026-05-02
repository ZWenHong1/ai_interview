package org.example.ai_interview.interview.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/*
 * 面试消息。
 *
 * CTO 视角：
 * 消息是面试系统最重要的事实记录之一。
 * 它既支撑候选人历史记录，也支撑评分、复盘、审计和模型质量分析。
 */
public record InterviewMessage(

        /*
         * 消息唯一标识。
         *
         * 说明：
         * 先在领域层生成 ID，后续无论接 MySQL、PostgreSQL 还是消息队列，都能保持幂等。
         */
        String id,

        /*
         * 消息说话人。
         *
         * 说明：
         * 用枚举限制来源，避免后续出现 "ai"、"AI"、"assistant" 等不可控字符串。
         */
        InterviewSpeaker speaker,

        /*
         * 消息正文。
         *
         * 说明：
         * 当前保存最终文本；后续可以扩展 partial/final 字段支持流式输出。
         */
        String content,

        /*
         * 创建时间。
         *
         * 说明：
         * 使用 Instant 保持服务端时间语义，展示层再转换为用户时区。
         */
        Instant createdAt
) {

    /*
     * 创建一条新的面试消息。
     *
     * @param speaker 消息说话人
     * @param content 消息正文
     * @return 带有 ID 和时间戳的不可变消息
     */
    public static InterviewMessage create(InterviewSpeaker speaker, String content) {
        /* 校验说话人，避免写入没有业务归属的消息。 */
        Objects.requireNonNull(speaker, "speaker must not be null");

        /* 校验正文，避免空消息污染面试报告和评分上下文。 */
        if (content == null || content.isBlank()) {
            /* 抛出参数异常，明确这是调用方输入问题，而不是会话状态问题。 */
            throw new IllegalArgumentException("content must not be blank");
        }

        /* 创建不可变消息，ID 和时间在领域层一次性确定。 */
        return new InterviewMessage(
                /* 使用 UUID 作为第一阶段实现，后续可替换为雪花 ID 或数据库序列。 */
                UUID.randomUUID().toString(),
                /* 保存结构化说话人，支撑后续统计和审计。 */
                speaker,
                /* 去除首尾空白，保证报告生成时内容干净。 */
                content.trim(),
                /* 使用 UTC 时间点，避免服务器时区变化造成排序错误。 */
                Instant.now()
        );
    }
}
