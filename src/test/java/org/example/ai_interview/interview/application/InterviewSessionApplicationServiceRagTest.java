package org.example.ai_interview.interview.application;

import org.example.ai_interview.ai.application.FollowUpGenerationContext;
import org.example.ai_interview.ai.application.InterviewAiGateway;
import org.example.ai_interview.knowledge.application.KnowledgeApplicationService;
import org.example.ai_interview.knowledge.application.KnowledgeAugmentationQuery;
import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeSearchResultItem;
import org.example.ai_interview.interview.infrastructure.InterviewMessageRepository;
import org.example.ai_interview.interview.infrastructure.InterviewSessionCacheRepository;
import org.example.ai_interview.interview.infrastructure.InterviewSessionRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/*
 * 面试会话 RAG 接入测试。
 *
 * CTO 视角：
 * 这里验证的是主链路用例编排是否真的把知识结果带到了 AI 上下文中。
 */
class InterviewSessionApplicationServiceRagTest {

    /*
     * AI 追问时应该把知识检索结果注入追问上下文。
     */
    @Test
    void createAiFollowUp_shouldAttachKnowledgeResultsToContext() {
        /* 准备仓储和 AI 网关桩。 */
        InterviewSessionRepository interviewSessionRepository = mock(InterviewSessionRepository.class);
        InterviewMessageRepository interviewMessageRepository = mock(InterviewMessageRepository.class);
        InterviewSessionCacheRepository interviewSessionCacheRepository = mock(InterviewSessionCacheRepository.class);
        InterviewAiGateway interviewAiGateway = mock(InterviewAiGateway.class);
        KnowledgeApplicationService knowledgeApplicationService = mock(KnowledgeApplicationService.class);

        /* 准备会话摘要和消息数据。 */
        when(interviewSessionRepository.findSessionSummary("session-001")).thenReturn(Optional.of(Map.of(
                "templateName", "Java 后端面试",
                "templateId", "template-java-backend-mid",
                "jobRole", "Java Backend Engineer",
                "seniorityLevel", "P6",
                "startedAt", Timestamp.from(Instant.now())
        )));
        when(interviewMessageRepository.findMessagesBySessionNo("session-001")).thenReturn(List.of(
                Map.of("speaker", "CANDIDATE", "content", "我会先排查慢查询日志。")
        ));
        when(interviewMessageRepository.findSessionId("session-001")).thenReturn(1L);
        when(interviewMessageRepository.findNextSequenceNo(1L)).thenReturn(2);
        when(interviewAiGateway.generateFollowUp(any(FollowUpGenerationContext.class))).thenReturn("请继续说明如何判断是否发生了大量回表？");
        when(knowledgeApplicationService.searchForAugmentation(argThat((KnowledgeAugmentationQuery query) ->
                "template-java-backend-mid".equals(query.templateCode())
                        && "Java Backend Engineer".equals(query.jobRole())
                        && query.tags().contains("followup")
                        && query.tags().contains("p6")
        )))
                .thenReturn(List.of(knowledgeItem("mysql-index", "索引命中但回表过多仍然可能导致慢查询")));

        /* 构造应用服务。 */
        InterviewSessionApplicationService service = new InterviewSessionApplicationService(
                interviewSessionRepository,
                interviewMessageRepository,
                interviewSessionCacheRepository,
                interviewAiGateway,
                knowledgeApplicationService
        );

        /* 触发 AI 追问。 */
        service.createAiFollowUp("session-001");

        /* 捕获 AI 上下文并断言知识已注入。 */
        ArgumentCaptor<FollowUpGenerationContext> captor = ArgumentCaptor.forClass(FollowUpGenerationContext.class);
        verify(interviewAiGateway).generateFollowUp(captor.capture());
        assertEquals(1, captor.getValue().knowledgeItems().size());
        assertEquals("mysql-index", captor.getValue().knowledgeItems().get(0).getTitle());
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
        item.setScore(0.93d);
        return item;
    }
}
