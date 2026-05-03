package org.example.ai_interview.report.application;

import org.example.ai_interview.ai.application.InterviewAiGateway;
import org.example.ai_interview.ai.application.ReportGenerationContext;
import org.example.ai_interview.ai.application.StructuredInterviewReport;
import org.example.ai_interview.ai.application.StructuredScoreItem;
import org.example.ai_interview.interview.infrastructure.InterviewSessionRepository;
import org.example.ai_interview.interview.infrastructure.InterviewMessageRepository;
import org.example.ai_interview.knowledge.application.KnowledgeApplicationService;
import org.example.ai_interview.knowledge.application.KnowledgeAugmentationQuery;
import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeSearchResultItem;
import org.example.ai_interview.report.infrastructure.InterviewReportRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/*
 * 面试报告应用服务。
 *
 * CTO 视角：
 * 报告生成是独立业务能力，既依赖面试消息事实，也服务历史详情、导出和后续数据分析。
 */
@Service
public class InterviewReportApplicationService {

    /*
     * 报告仓储。
     *
     * 说明：
     * 负责报告主记录和评分项持久化。
     */
    private final InterviewReportRepository interviewReportRepository;

    /*
     * 消息仓储。
     *
     * 说明：
     * 报告生成需要读取面试消息事实。
     */
    private final InterviewMessageRepository interviewMessageRepository;

    /*
     * 会话仓储。
     *
     * 说明：
     * 报告生成需要读取模板与岗位上下文。
     */
    private final InterviewSessionRepository interviewSessionRepository;

    /*
     * 面试 AI 网关。
     *
     * 说明：
     * 负责真实报告生成，不让 report 应用服务直接依赖 Spring AI。
     */
    private final InterviewAiGateway interviewAiGateway;

    /*
     * 知识增强服务。
     *
     * 说明：
     * 负责在报告生成前补充可选知识上下文；关闭 RAG 时自动回空。
     */
    private final KnowledgeApplicationService knowledgeApplicationService;

    /*
     * 构造报告应用服务。
     *
     * @param interviewReportRepository 报告仓储
     * @param interviewMessageRepository 消息仓储
     */
    public InterviewReportApplicationService(
            InterviewReportRepository interviewReportRepository,
            InterviewMessageRepository interviewMessageRepository,
            InterviewSessionRepository interviewSessionRepository,
            InterviewAiGateway interviewAiGateway,
            KnowledgeApplicationService knowledgeApplicationService
    ) {
        /* 保存报告仓储依赖。 */
        this.interviewReportRepository = interviewReportRepository;

        /* 保存消息仓储依赖。 */
        this.interviewMessageRepository = interviewMessageRepository;

        /* 保存会话仓储依赖。 */
        this.interviewSessionRepository = interviewSessionRepository;

        /* 保存 AI 网关依赖。 */
        this.interviewAiGateway = interviewAiGateway;

        /* 保存知识增强服务依赖。 */
        this.knowledgeApplicationService = knowledgeApplicationService;
    }

    /*
     * 生成面试报告。
     *
     * @param sessionId 会话 ID
     * @return 报告数据
     */
    public Map<String, Object> generateReport(String sessionId) {
        /* 查询当前会话消息事实。 */
        List<Map<String, Object>> messages = interviewMessageRepository.findMessagesBySessionNo(sessionId);

        /* 查询会话摘要，用于提供模板、岗位和级别上下文。 */
        Map<String, Object> summary = interviewSessionRepository.findSessionSummary(sessionId).orElseThrow();

        /* 检索与当前岗位、级别和完整面试内容相关的知识片段。 */
        List<KnowledgeSearchResultItem> knowledgeItems = knowledgeApplicationService.searchForAugmentation(buildKnowledgeAugmentationQuery(
                String.valueOf(summary.get("templateId")),
                String.valueOf(summary.get("jobRole")),
                String.valueOf(summary.get("seniorityLevel")),
                String.valueOf(summary.get("templateName")),
                messages,
                "report"
        ));

        /* 先调用真实 AI 生成结构化报告；失败时不会触碰已有报告。 */
        StructuredInterviewReport generatedReport = interviewAiGateway.generateReport(new ReportGenerationContext(
                sessionId,
                String.valueOf(summary.get("templateName")),
                String.valueOf(summary.get("jobRole")),
                String.valueOf(summary.get("seniorityLevel")),
                messages,
                knowledgeItems
        ));

        /* 查询会话主键。 */
        long sessionPk = interviewReportRepository.findSessionId(sessionId);

        /* 只有新报告生成成功之后，才删除旧报告，避免失败时丢失历史结果。 */
        interviewReportRepository.deleteReportBySessionId(sessionPk);

        /* 生成新的报告编号。 */
        String reportNo = "report-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);

        /* 插入报告主记录。 */
        long reportPk = interviewReportRepository.insertReport(
                reportNo,
                sessionPk,
                generatedReport.overallScore(),
                generatedReport.overallLevel(),
                generatedReport.summary(),
                String.join("|", generatedReport.strengths()),
                String.join("|", generatedReport.weaknesses()),
                generatedReport.markdownReport()
        );

        /* 插入 AI 生成的评分项列表。 */
        for (StructuredScoreItem scoreItem : generatedReport.scoreItems()) {
            interviewReportRepository.insertScoreItem(
                    reportPk,
                    scoreItem.dimensionCode(),
                    scoreItem.dimensionName(),
                    scoreItem.score(),
                    scoreItem.evidence(),
                    scoreItem.suggestion()
            );
        }

        /* 返回重新加载后的真实报告。 */
        return reportDetail(sessionId);
    }

    /*
     * 查询面试报告。
     *
     * @param sessionId 会话 ID
     * @return 报告数据
     */
    public Map<String, Object> reportDetail(String sessionId) {
        /* 查询报告主记录。 */
        Optional<Map<String, Object>> reportOptional = interviewReportRepository.findReportBySessionNo(sessionId);

        /* 如果没有报告，直接按当前消息生成一份真实报告。 */
        if (reportOptional.isEmpty()) {
            return generateReport(sessionId);
        }

        /* 拿到报告主记录。 */
        Map<String, Object> reportRow = reportOptional.get();

        /* 查询评分项。 */
        List<Map<String, Object>> scoreItems = interviewReportRepository.findScoreItems(((Number) reportRow.get("id")).longValue());

        /* 组装最终返回结构。 */
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("reportId", reportRow.get("reportId"));
        response.put("sessionId", reportRow.get("sessionId"));
        response.put("overallScore", reportRow.get("overallScore"));
        response.put("overallLevel", reportRow.get("overallLevel"));
        response.put("summary", reportRow.get("summary"));
        response.put("strengths", splitText(reportRow.get("strengthsText")));
        response.put("weaknesses", splitText(reportRow.get("weaknessesText")));
        response.put("scoreItems", scoreItems);
        response.put("markdownReport", reportRow.get("markdownReport"));
        response.put("generatedAt", String.valueOf(reportRow.get("generatedAt")));
        return response;
    }

    private List<String> splitText(Object value) {
        if (value == null) {
            return List.of();
        }
        return List.of(String.valueOf(value).split("\\|")).stream()
                .filter(item -> !item.isBlank())
                .toList();
    }

    /*
     * 构造知识检索查询词。
     *
     * @param jobRole 岗位
     * @param seniorityLevel 级别
     * @param templateName 模板名
     * @param messages 面试消息
     * @return 检索查询词
     */
    private KnowledgeAugmentationQuery buildKnowledgeAugmentationQuery(
            String templateCode,
            String jobRole,
            String seniorityLevel,
            String templateName,
            List<Map<String, Object>> messages,
            String sceneTag
    ) {
        /* 把岗位、级别、模板和完整候选人回答压缩为检索语义。 */
        String content = messages.stream()
                .map(item -> String.valueOf(item.get("content")))
                .reduce((left, right) -> left + " " + right)
                .orElse("");
        return new KnowledgeAugmentationQuery(
                (jobRole + " " + seniorityLevel + " " + templateName + " " + content).trim(),
                4,
                templateCode,
                jobRole,
                List.of(sceneTag, seniorityLevel == null ? "" : seniorityLevel.toLowerCase())
        );
    }
}
