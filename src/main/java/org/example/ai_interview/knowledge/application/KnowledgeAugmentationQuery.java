package org.example.ai_interview.knowledge.application;

import java.util.List;

/*
 * AI 主链路知识增强查询对象。
 *
 * CTO 视角：
 * 主链路不应直接拼装 KnowledgeSearchRequest，
 * 这里用更稳定的应用层对象表达“我为什么检索、按什么源过滤”。
 */
public record KnowledgeAugmentationQuery(
        String query,
        int topK,
        String templateCode,
        String jobRole,
        List<String> tags
) {
}
