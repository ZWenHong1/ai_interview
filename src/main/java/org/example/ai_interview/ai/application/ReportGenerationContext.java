package org.example.ai_interview.ai.application;

import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeSearchResultItem;

import java.util.List;
import java.util.Map;

/*
 * AI 报告生成上下文。
 *
 * CTO 视角：
 * 报告生成依赖完整面试事实，但对模型调用层来说只需要稳定、扁平的上下文对象。
 */
public record ReportGenerationContext(
        String sessionId,
        String templateName,
        String jobRole,
        String seniorityLevel,
        List<Map<String, Object>> messages,
        List<KnowledgeSearchResultItem> knowledgeItems
) {
}
