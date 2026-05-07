package org.example.ai_interview.ai.application;

import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeSearchResultItem;
import org.example.ai_interview.tenant.application.TenantConfigApplicationService;
import org.example.ai_interview.tenant.application.TenantRuntimeConfigService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

/*
 * Prompt 工厂测试。
 *
 * CTO 视角：
 * RAG 真正接入主链路的关键不是"查到了知识"，
 * 而是"知识被稳定、可控地注入 Prompt"。
 */
class InterviewPromptFactoryTest {

    /*
     * 当追问上下文包含知识片段时，用户提示词应该带上知识参考。
     */
    @Test
    void buildFollowUpUserPrompt_shouldIncludeKnowledgeContext() {
        /* 准备包含知识片段的追问上下文。 */
        TenantRuntimeConfigService mockConfigService = new TenantRuntimeConfigService(
                mock(TenantConfigApplicationService.class),
                new com.fasterxml.jackson.databind.ObjectMapper()
        );
        InterviewPromptFactory promptFactory = new InterviewPromptFactory(mockConfigService);
        String prompt = promptFactory.buildFollowUpUserPrompt(new FollowUpGenerationContext(
                "session-001",
                "Java 后端面试",
                "Java Backend Engineer",
                "P6",
                List.of(Map.of("speaker", "CANDIDATE", "content", "我会先排查慢查询日志。")),
                List.of(knowledgeItem("mysql-index", "MySQL 索引命中后仍可能因回表过多导致慢查询"))
        ));

        /* 断言 Prompt 中包含知识参考区块。 */
        assertTrue(prompt.contains("知识参考如下"));
        assertTrue(prompt.contains("mysql-index"));
        assertTrue(prompt.contains("回表过多"));
    }

    /*
     * 当报告上下文包含知识片段时，报告提示词也应该带上知识参考。
     */
    @Test
    void buildReportUserPrompt_shouldIncludeKnowledgeContext() {
        /* 准备包含知识片段的报告上下文。 */
        TenantRuntimeConfigService mockConfigService = new TenantRuntimeConfigService(
                mock(TenantConfigApplicationService.class),
                new com.fasterxml.jackson.databind.ObjectMapper()
        );
        InterviewPromptFactory promptFactory = new InterviewPromptFactory(mockConfigService);
        String prompt = promptFactory.buildReportUserPrompt(new ReportGenerationContext(
                "session-001",
                "Java 后端面试",
                "Java Backend Engineer",
                "P6",
                List.of(Map.of("speaker", "CANDIDATE", "content", "我会先排查慢查询日志。")),
                List.of(knowledgeItem("report-guide", "优秀报告应给出证据、建议和维度化评分"))
        ));

        /* 断言 Prompt 中包含知识参考区块。 */
        assertTrue(prompt.contains("知识参考如下"));
        assertTrue(prompt.contains("report-guide"));
        assertTrue(prompt.contains("维度化评分"));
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
        item.setDocumentCode(title);
        item.setTitle(title);
        item.setChunkText(chunkText);
        item.setScore(0.91d);
        return item;
    }
}
