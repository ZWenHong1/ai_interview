package org.example.ai_interview.ai.application;

/*
 * 结构化评分项。
 *
 * CTO 视角：
 * 评分项要和数据库 `score_items` 一一对应，避免在落库时再做不必要映射猜测。
 */
public record StructuredScoreItem(
        String dimensionCode,
        String dimensionName,
        double score,
        String evidence,
        String suggestion
) {
}
