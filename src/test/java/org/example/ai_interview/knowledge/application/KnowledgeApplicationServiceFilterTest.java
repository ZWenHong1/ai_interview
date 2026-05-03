package org.example.ai_interview.knowledge.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.knowledge.infrastructure.KnowledgeRagProperties;
import org.example.ai_interview.knowledge.infrastructure.mapper.EmbeddingDocumentMapper;
import org.example.ai_interview.knowledge.infrastructure.mapper.KnowledgeChunkMapper;
import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeSearchRequest;
import org.example.ai_interview.tenant.application.TenantRuntimeConfigService;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/*
 * 知识检索过滤测试。
 *
 * CTO 视角：
 * 这组测试直接验证检索过滤语义，避免主链路带了过滤参数但底层没有真正执行。
 */
class KnowledgeApplicationServiceFilterTest {

    /*
     * 搜索时应该按模板、岗位和标签过滤知识源。
     */
    @Test
    void search_shouldFilterByTemplateCodeJobRoleAndTags() {
        /* 准备依赖桩。 */
        EmbeddingDocumentMapper embeddingDocumentMapper = mock(EmbeddingDocumentMapper.class);
        KnowledgeChunkMapper knowledgeChunkMapper = mock(KnowledgeChunkMapper.class);
        AuditLogApplicationService auditLogApplicationService = mock(AuditLogApplicationService.class);
        VectorStore vectorStore = mock(VectorStore.class);
        KnowledgeRagProperties ragProperties = new KnowledgeRagProperties();
        ragProperties.setEnabled(true);
        TenantRuntimeConfigService tenantRuntimeConfigService = mock(TenantRuntimeConfigService.class);
        when(tenantRuntimeConfigService.isTenantRagEnabled(true)).thenReturn(true);

        /* 准备向量搜索结果，只有一条符合全部过滤条件。 */
        when(vectorStore.similaritySearch(any(SearchRequest.class))).thenReturn(List.of(
                new Document("命中内容", Map.of(
                        "chunkCode", "chunk-1",
                        "documentCode", "doc-1",
                        "title", "命中文档",
                        "templateCode", "template-java-backend-mid",
                        "jobRole", "Java Backend Engineer",
                        "tags", List.of("followup", "p6", "mysql")
                )),
                new Document("错误模板内容", Map.of(
                        "chunkCode", "chunk-2",
                        "documentCode", "doc-2",
                        "title", "错误模板",
                        "templateCode", "template-frontend-mid",
                        "jobRole", "Java Backend Engineer",
                        "tags", List.of("followup", "p6", "mysql")
                )),
                new Document("错误标签内容", Map.of(
                        "chunkCode", "chunk-3",
                        "documentCode", "doc-3",
                        "title", "错误标签",
                        "templateCode", "template-java-backend-mid",
                        "jobRole", "Java Backend Engineer",
                        "tags", List.of("report", "p6")
                ))
        ));

        /* 构造应用服务。 */
        KnowledgeApplicationService service = new KnowledgeApplicationService(
                embeddingDocumentMapper,
                knowledgeChunkMapper,
                auditLogApplicationService,
                ragProperties,
                Optional.of(vectorStore),
                tenantRuntimeConfigService,
                new ObjectMapper()
        );

        /* 构造过滤请求。 */
        KnowledgeSearchRequest request = new KnowledgeSearchRequest();
        request.setQuery("慢查询");
        request.setTopK(5);
        request.setTemplateCode("template-java-backend-mid");
        request.setJobRole("Java Backend Engineer");
        request.setTags(List.of("followup", "p6"));

        /* 执行搜索并断言只保留命中项。 */
        assertEquals(1, service.search(request).size());
        assertEquals("命中文档", service.search(request).get(0).getTitle());
    }
}
