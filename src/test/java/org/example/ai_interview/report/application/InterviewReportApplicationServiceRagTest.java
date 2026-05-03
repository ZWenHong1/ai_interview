package org.example.ai_interview.report.application;

import org.example.ai_interview.ai.application.InterviewAiGateway;
import org.example.ai_interview.ai.application.ReportGenerationContext;
import org.example.ai_interview.ai.application.StructuredInterviewReport;
import org.example.ai_interview.ai.application.StructuredScoreItem;
import org.example.ai_interview.interview.infrastructure.InterviewMessageRepository;
import org.example.ai_interview.interview.infrastructure.InterviewSessionRepository;
import org.example.ai_interview.knowledge.application.KnowledgeApplicationService;
import org.example.ai_interview.knowledge.application.KnowledgeAugmentationQuery;
import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeSearchResultItem;
import org.example.ai_interview.report.infrastructure.InterviewReportRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/*
 * 报告 RAG 接入测试。
 *
 * CTO 视角：
 * 报告链路也必须拿到知识上下文，否则 RAG 只增强了追问而没有增强最终评估。
 */
class InterviewReportApplicationServiceRagTest {

    /*
     * 生成报告时应该把知识检索结果注入报告上下文。
     */
    @Test
    void generateReport_shouldAttachKnowledgeResultsToContext() {
        /* 准备仓储和 AI 网关桩。 */
        InterviewReportRepository interviewReportRepository = mock(InterviewReportRepository.class);
        InterviewMessageRepository interviewMessageRepository = mock(InterviewMessageRepository.class);
        InterviewSessionRepository interviewSessionRepository = mock(InterviewSessionRepository.class);
        InterviewAiGateway interviewAiGateway = mock(InterviewAiGateway.class);
        KnowledgeApplicationService knowledgeApplicationService = mock(KnowledgeApplicationService.class);

        /* 准备输入数据。 */
        when(interviewMessageRepository.findMessagesBySessionNo("session-001")).thenReturn(List.of(
                Map.of("speaker", "CANDIDATE", "content", "我会先排查慢查询日志。")
        ));
        when(interviewSessionRepository.findSessionSummary("session-001")).thenReturn(Optional.of(Map.of(
                "templateName", "Java 后端面试",
                "templateId", "template-java-backend-mid",
                "jobRole", "Java Backend Engineer",
                "seniorityLevel", "P6"
        )));
        when(interviewAiGateway.generateReport(any(ReportGenerationContext.class))).thenReturn(new StructuredInterviewReport(
                88.0d,
                "GOOD",
                "总结",
                List.of("优势"),
                List.of("不足"),
                List.of(new StructuredScoreItem("analysis", "问题分析", 88.0d, "证据", "建议")),
                "# 报告"
        ));
        when(knowledgeApplicationService.searchForAugmentation(argThat((KnowledgeAugmentationQuery query) ->
                "template-java-backend-mid".equals(query.templateCode())
                        && "Java Backend Engineer".equals(query.jobRole())
                        && query.tags().contains("report")
                        && query.tags().contains("p6")
        )))
                .thenReturn(List.of(knowledgeItem("report-guide", "高质量报告需要结合知识证据输出评分建议")));
        when(interviewReportRepository.findSessionId("session-001")).thenReturn(1L);
        when(interviewReportRepository.insertReport(any(), eq(1L), eq(88.0d), eq("GOOD"), eq("总结"), any(), any(), eq("# 报告")))
                .thenReturn(2L);
        when(interviewReportRepository.findReportBySessionNo("session-001")).thenReturn(Optional.of(Map.of(
                "id", 2L,
                "reportId", "report-001",
                "sessionId", "session-001",
                "overallScore", 88.0d,
                "overallLevel", "GOOD",
                "summary", "总结",
                "strengthsText", "优势",
                "weaknessesText", "不足",
                "markdownReport", "# 报告",
                "generatedAt", "2026-05-02T00:00:00Z"
        )));
        when(interviewReportRepository.findScoreItems(2L)).thenReturn(List.of(
                Map.of("dimensionCode", "analysis", "dimensionName", "问题分析", "score", 88.0d, "evidence", "证据", "suggestion", "建议")
        ));

        /* 构造应用服务。 */
        InterviewReportApplicationService service = new InterviewReportApplicationService(
                interviewReportRepository,
                interviewMessageRepository,
                interviewSessionRepository,
                interviewAiGateway,
                knowledgeApplicationService
        );

        /* 触发报告生成。 */
        service.generateReport("session-001");

        /* 捕获报告上下文并断言知识已注入。 */
        ArgumentCaptor<ReportGenerationContext> captor = ArgumentCaptor.forClass(ReportGenerationContext.class);
        verify(interviewAiGateway).generateReport(captor.capture());
        assertEquals(1, captor.getValue().knowledgeItems().size());
        assertEquals("report-guide", captor.getValue().knowledgeItems().get(0).getTitle());
    }

    /*
     * 构造知识结果项。
     *
     * @param title 标题
     * @param chunkText 知识正文
     * @return 知识结果项
     */
    private KnowledgeSearchResultItem knowledgeItem(String title, String chunkText) {
        /* 使用最小字段构造测试数据。 */
        KnowledgeSearchResultItem item = new KnowledgeSearchResultItem();
        item.setTitle(title);
        item.setDocumentCode(title);
        item.setChunkText(chunkText);
        item.setScore(0.89d);
        return item;
    }
}
