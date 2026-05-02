package org.example.ai_interview.knowledge.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.common.security.SecurityUtils;
import org.example.ai_interview.knowledge.domain.EmbeddingDocumentEntity;
import org.example.ai_interview.knowledge.domain.KnowledgeChunkEntity;
import org.example.ai_interview.knowledge.infrastructure.KnowledgeRagProperties;
import org.example.ai_interview.knowledge.infrastructure.KnowledgeDisabledException;
import org.example.ai_interview.knowledge.infrastructure.mapper.EmbeddingDocumentMapper;
import org.example.ai_interview.knowledge.infrastructure.mapper.KnowledgeChunkMapper;
import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeDocumentUpsertRequest;
import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeSearchRequest;
import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeSearchResultItem;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Optional;

/*
 * 知识检索应用服务。
 *
 * CTO 视角：
 * MySQL 负责知识元数据，Elasticsearch 负责向量索引与语义检索，这是企业项目里最稳的分层方式之一。
 */
@Service
public class KnowledgeApplicationService {

    private final EmbeddingDocumentMapper embeddingDocumentMapper;
    private final KnowledgeChunkMapper knowledgeChunkMapper;
    private final AuditLogApplicationService auditLogApplicationService;
    private final KnowledgeRagProperties knowledgeRagProperties;
    private final Optional<VectorStore> vectorStore;
    private final ObjectMapper objectMapper;

    public KnowledgeApplicationService(
            EmbeddingDocumentMapper embeddingDocumentMapper,
            KnowledgeChunkMapper knowledgeChunkMapper,
            AuditLogApplicationService auditLogApplicationService,
            KnowledgeRagProperties knowledgeRagProperties,
            Optional<VectorStore> vectorStore,
            ObjectMapper objectMapper
    ) {
        this.embeddingDocumentMapper = embeddingDocumentMapper;
        this.knowledgeChunkMapper = knowledgeChunkMapper;
        this.auditLogApplicationService = auditLogApplicationService;
        this.knowledgeRagProperties = knowledgeRagProperties;
        this.vectorStore = vectorStore;
        this.objectMapper = objectMapper;
    }

    public List<EmbeddingDocumentEntity> listDocuments() {
        return embeddingDocumentMapper.selectList(new LambdaQueryWrapper<EmbeddingDocumentEntity>().orderByDesc(EmbeddingDocumentEntity::getId));
    }

    public EmbeddingDocumentEntity ingestDocument(KnowledgeDocumentUpsertRequest request) {
        if (!knowledgeRagProperties.isEnabled()) {
            throw new BusinessException("RAG_DISABLED", "当前未启用 Elasticsearch 向量检索能力", HttpStatus.BAD_REQUEST);
        }

        if (vectorStore.isEmpty()) {
            throw new BusinessException("RAG_DISABLED", "当前未配置 Elasticsearch VectorStore", HttpStatus.BAD_REQUEST);
        }

        EmbeddingDocumentEntity documentEntity = embeddingDocumentMapper.selectOne(
                new LambdaQueryWrapper<EmbeddingDocumentEntity>().eq(EmbeddingDocumentEntity::getDocumentCode, request.getDocumentCode())
        );

        if (documentEntity == null) {
            documentEntity = new EmbeddingDocumentEntity();
            documentEntity.setDocumentCode(request.getDocumentCode());
            documentEntity.setDocumentType(request.getDocumentType());
            documentEntity.setTitle(request.getTitle());
            documentEntity.setSourceUri(request.getSourceUri());
            documentEntity.setStatus("ACTIVE");
            embeddingDocumentMapper.insert(documentEntity);
        }

        List<String> chunks = splitContent(request.getContent());
        List<Document> documents = new ArrayList<>();

        for (int index = 0; index < chunks.size(); index++) {
            String chunkCode = "chunk-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);

            KnowledgeChunkEntity chunkEntity = new KnowledgeChunkEntity();
            chunkEntity.setChunkCode(chunkCode);
            chunkEntity.setDocumentId(documentEntity.getId());
            chunkEntity.setChunkIndex(index);
            chunkEntity.setChunkText(chunks.get(index));
            chunkEntity.setMetadataJson(toJson(Map.of(
                    "documentCode", documentEntity.getDocumentCode(),
                    "title", documentEntity.getTitle(),
                    "documentType", documentEntity.getDocumentType()
            )));
            chunkEntity.setStatus("ACTIVE");
            knowledgeChunkMapper.insert(chunkEntity);

            documents.add(new Document(
                    chunks.get(index),
                    Map.of(
                            "chunkCode", chunkCode,
                            "documentCode", documentEntity.getDocumentCode(),
                            "title", documentEntity.getTitle()
                    )
            ));
        }

        vectorStore.get().add(documents);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "INGEST", "KNOWLEDGE_DOCUMENT", String.valueOf(documentEntity.getId()), "导入知识文档:" + request.getDocumentCode());
        return documentEntity;
    }

    public List<KnowledgeSearchResultItem> search(KnowledgeSearchRequest request) {
        if (!knowledgeRagProperties.isEnabled()) {
            throw new BusinessException("RAG_DISABLED", "当前未启用 Elasticsearch 向量检索能力", HttpStatus.BAD_REQUEST);
        }

        if (vectorStore.isEmpty()) {
            throw new BusinessException("RAG_DISABLED", "当前未配置 Elasticsearch VectorStore", HttpStatus.BAD_REQUEST);
        }

        List<Document> documents = vectorStore.get().similaritySearch(SearchRequest.builder()
                .query(request.getQuery())
                .topK(request.getTopK())
                .build());

        List<KnowledgeSearchResultItem> results = new ArrayList<>();
        for (Document document : documents) {
            KnowledgeSearchResultItem item = new KnowledgeSearchResultItem();
            item.setChunkCode(String.valueOf(document.getMetadata().get("chunkCode")));
            item.setDocumentCode(String.valueOf(document.getMetadata().get("documentCode")));
            item.setTitle(String.valueOf(document.getMetadata().get("title")));
            item.setChunkText(document.getText());
            item.setScore(document.getScore());
            results.add(item);
        }
        return results;
    }

    private List<String> splitContent(String content) {
        List<String> chunks = new ArrayList<>();
        String[] paragraphs = content.split("\\r?\\n");
        StringBuilder builder = new StringBuilder();
        for (String paragraph : paragraphs) {
            if (builder.length() + paragraph.length() > 300 && builder.length() > 0) {
                chunks.add(builder.toString().trim());
                builder.setLength(0);
            }
            builder.append(paragraph).append('\n');
        }
        if (builder.length() > 0) {
            chunks.add(builder.toString().trim());
        }
        return chunks.isEmpty() ? List.of(content) : chunks;
    }

    private String toJson(Map<String, Object> value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new BusinessException("INTERNAL_ERROR", "知识元数据序列化失败", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
