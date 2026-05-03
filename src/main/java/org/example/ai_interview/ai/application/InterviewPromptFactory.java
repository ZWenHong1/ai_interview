package org.example.ai_interview.ai.application;

import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeSearchResultItem;
import org.example.ai_interview.tenant.application.TenantRuntimeConfigService;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/*
 * 面试 Prompt 工厂。
 *
 * CTO 视角：
 * Prompt 组装属于 AI 应用层职责，支持租户级 PROMPT_POLICY 策略覆盖。
 */
@Component
public class InterviewPromptFactory {

    private final TenantRuntimeConfigService tenantRuntimeConfigService;

    public InterviewPromptFactory(TenantRuntimeConfigService tenantRuntimeConfigService) {
        this.tenantRuntimeConfigService = tenantRuntimeConfigService;
    }

    /*
     * 构造追问系统提示词。
     *
     * 支持租户级 PROMPT_POLICY 策略覆盖：
     * - templateOverrides 可按 templateCode 覆盖默认 Prompt
     * - defaultFollowUpTemplate 可设置全局默认追问模板
     *
     * @param context 追问上下文
     * @return 系统提示词
     */
    public String buildFollowUpSystemPrompt(FollowUpGenerationContext context) {
        /* 获取租户级 Prompt 策略 */
        Map<String, Object> promptPolicy = tenantRuntimeConfigService.getPromptPolicy();

        /* 检查是否有模板覆盖 */
        String customPrompt = getCustomPrompt(promptPolicy, "templateOverrides", context.templateName(), "followUpSystem");
        if (customPrompt != null) {
            return customPrompt;
        }

        /* 使用默认追问系统提示词 */
        return """
                你是一个专业的中文技术面试官。
                当前岗位：%s
                当前级别：%s
                模板名称：%s

                你的任务是基于最近对话内容，提出下一条自然、专业、单句的追问。
                约束：
                1. 只返回一条追问文本，不要返回解释。
                2. 不要加标题、编号、Markdown。
                3. 追问必须紧扣候选人刚才的回答。
                4. 追问语气专业，适合真实面试场景。
                """.formatted(
                safeText(context.jobRole()),
                safeText(context.seniorityLevel()),
                safeText(context.templateName())
        );
    }

    /*
     * 构造追问用户提示词。
     *
     * @param context 追问上下文
     * @return 用户提示词
     */
    public String buildFollowUpUserPrompt(FollowUpGenerationContext context) {
        /* 将最近消息压缩成清晰上下文，帮助模型理解当前轮次状态。 */
        return joinSections(List.of(
                "最近对话如下：\n" + formatMessages(context.recentMessages()),
                formatKnowledgeItems(context.knowledgeItems())
        ));
    }

    /*
     * 构造报告系统提示词。
     *
     * 支持租户级 PROMPT_POLICY 策略覆盖：
     * - templateOverrides 可按 templateCode 覆盖默认 Prompt
     * - defaultReportTemplate 可设置全局默认报告模板
     *
     * @param context 报告上下文
     * @return 系统提示词
     */
    public String buildReportSystemPrompt(ReportGenerationContext context) {
        /* 获取租户级 Prompt 策略 */
        Map<String, Object> promptPolicy = tenantRuntimeConfigService.getPromptPolicy();

        /* 检查是否有模板覆盖 */
        String customPrompt = getCustomPrompt(promptPolicy, "templateOverrides", context.templateName(), "reportSystem");
        if (customPrompt != null) {
            return customPrompt;
        }

        /* 使用默认报告系统提示词 */
        return """
                你是一个专业的中文技术面试评估官。
                当前岗位：%s
                当前级别：%s
                模板名称：%s

                请基于完整面试消息生成结构化报告，并且必须只返回 JSON。
                JSON 结构必须严格包含以下字段：
                {
                  "overallScore": number,
                  "overallLevel": "PASS" | "GOOD" | "EXCELLENT" | "WEAK",
                  "summary": string,
                  "strengths": [string, ...],
                  "weaknesses": [string, ...],
                  "scoreItems": [
                    {
                      "dimensionCode": string,
                      "dimensionName": string,
                      "score": number,
                      "evidence": string,
                      "suggestion": string
                    }
                  ],
                  "markdownReport": string
                }

                约束：
                1. 只返回 JSON，不要返回解释。
                2. overallScore 范围 0-100。
                3. scoreItems 至少给出 2 个维度。
                4. markdownReport 必须是完整 Markdown 文本。
                """.formatted(
                safeText(context.jobRole()),
                safeText(context.seniorityLevel()),
                safeText(context.templateName())
        );
    }

    /*
     * 构造报告用户提示词。
     *
     * @param context 报告上下文
     * @return 用户提示词
     */
    public String buildReportUserPrompt(ReportGenerationContext context) {
        /* 把完整消息传给模型作为评分依据。 */
        return joinSections(List.of(
                "完整面试消息如下：\n" + formatMessages(context.messages()),
                formatKnowledgeItems(context.knowledgeItems())
        ));
    }

    /*
     * 拼接 Prompt 分段。
     *
     * @param sections 分段列表
     * @return 合并后的 Prompt 文本
     */
    private String joinSections(List<String> sections) {
        /* 过滤空段并按双换行拼接，保证 Prompt 结构清晰。 */
        return sections.stream()
                .filter(item -> item != null && !item.isBlank())
                .collect(Collectors.joining("\n\n"));
    }

    /*
     * 格式化消息列表。
     *
     * @param messages 消息列表
     * @return 文本上下文
     */
    private String formatMessages(List<Map<String, Object>> messages) {
        /* 将消息按“说话人:内容”的形式压缩成 prompt 文本。 */
        return messages.stream()
                .map(message -> safeText(message.get("speaker")) + ": " + safeText(message.get("content")))
                .collect(Collectors.joining("\n"));
    }

    /*
     * 格式化知识结果项。
     *
     * @param knowledgeItems 知识结果列表
     * @return 知识文本分段
     */
    private String formatKnowledgeItems(List<KnowledgeSearchResultItem> knowledgeItems) {
        /* 没有知识结果时直接返回空串，不污染 Prompt。 */
        if (knowledgeItems == null || knowledgeItems.isEmpty()) {
            return "";
        }

        /* 将知识片段按标题和正文展开，作为补充参考而非硬约束。 */
        List<String> lines = new ArrayList<>();
        lines.add("知识参考如下：");
        for (KnowledgeSearchResultItem item : knowledgeItems) {
            lines.add("- 标题: " + safeText(item.getTitle()));
            lines.add("  文档编码: " + safeText(item.getDocumentCode()));
            lines.add("  相关片段: " + safeText(item.getChunkText()));
            lines.add("  相关度: " + safeText(item.getScore()));
        }
        lines.add("请优先基于面试对话生成结果，只有在知识片段确实相关时才作为补充参考。");
        return String.join("\n", lines);
    }

    /*
     * 安全输出文本。
     *
     * @param value 任意值
     * @return 文本
     */
    private String safeText(Object value) {
        /* null 统一转空串，避免 prompt 中出现 null 字样污染语义。 */
        return value == null ? "" : String.valueOf(value);
    }

    /*
     * 从策略 Map 中获取自定义 Prompt。
     *
     * @param policy 策略 Map
     * @param overridesKey 覆盖键名（如 templateOverrides）
     * @param templateCode 模板编码
     * @param promptKey Prompt 键名（如 followUpSystem / reportSystem）
     * @return 自定义 Prompt，不存在时返回 null
     */
    @SuppressWarnings("unchecked")
    private String getCustomPrompt(Map<String, Object> policy, String overridesKey, String templateCode, String promptKey) {
        if (policy == null || policy.isEmpty()) {
            return null;
        }

        Object overridesObj = policy.get(overridesKey);
        if (overridesObj instanceof Map<?, ?> overrides) {
            Object templateObj = overrides.get(templateCode);
            if (templateObj instanceof Map<?, ?> templateConfig) {
                Object promptObj = templateConfig.get(promptKey);
                if (promptObj instanceof String prompt && !prompt.isBlank()) {
                    return prompt;
                }
            }
        }

        return null;
    }
}
