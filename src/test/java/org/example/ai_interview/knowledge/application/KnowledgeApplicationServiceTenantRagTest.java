package org.example.ai_interview.knowledge.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.knowledge.infrastructure.KnowledgeRagProperties;
import org.example.ai_interview.knowledge.infrastructure.mapper.EmbeddingDocumentMapper;
import org.example.ai_interview.knowledge.infrastructure.mapper.KnowledgeChunkMapper;
import org.example.ai_interview.tenant.application.TenantRuntimeConfigService;
import org.junit.jupiter.api.Test;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/*
 * 知识应用服务租户 RAG 开关测试。
 *
 * CTO 视角：
 * 只有当全局开启时还能被租户配置单独关闭，RAG 才真正具备租户级运营能力。
 */
class KnowledgeApplicationServiceTenantRagTest {

    /*
     * 当租户级 RAG 开关关闭时，知识增强应直接回空。
     */
    @Test
    void searchForAugmentation_shouldReturnEmptyWhenTenantRagDisabled() {
        /* 准备依赖桩。 */
        EmbeddingDocumentMapper embeddingDocumentMapper = mock(EmbeddingDocumentMapper.class);
        KnowledgeChunkMapper knowledgeChunkMapper = mock(KnowledgeChunkMapper.class);
        AuditLogApplicationService auditLogApplicationService = mock(AuditLogApplicationService.class);
        VectorStore vectorStore = mock(VectorStore.class);
        KnowledgeRagProperties ragProperties = new KnowledgeRagProperties();
        ragProperties.setEnabled(true);
        TenantRuntimeConfigService tenantRuntimeConfigService = mock(TenantRuntimeConfigService.class);
        when(tenantRuntimeConfigService.isTenantRagEnabled(true)).thenReturn(false);

        /* 构造应用服务并执行。 */
        KnowledgeApplicationService service = new KnowledgeApplicationService(
                embeddingDocumentMapper,
                knowledgeChunkMapper,
                auditLogApplicationService,
                ragProperties,
                Optional.of(vectorStore),
                tenantRuntimeConfigService,
                new ObjectMapper()
        );

        /* 断言租户关闭后直接回空且不访问向量库。 */
        assertEquals(0, service.searchForAugmentation("慢查询", 3).size());
        verifyNoInteractions(vectorStore);
    }
}
