package org.example.ai_interview.ai.application;

import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeSearchResultItem;

import java.util.List;
import java.util.Map;

/*
 * AI 追问生成上下文。
 *
 * CTO 视角：
 * 追问生成需要稳定的数据边界，不能把整个仓储层对象直接扔给模型层。
 */
public record FollowUpGenerationContext(
        String sessionId,
        String templateName,
        String jobRole,
        String seniorityLevel,
        List<Map<String, Object>> recentMessages,
        List<KnowledgeSearchResultItem> knowledgeItems
) {
}
