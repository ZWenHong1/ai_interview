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
import org.example.ai_interview.tenant.application.TenantRuntimeConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/*
 * 知识检索应用服务。
 *
 * CTO 视角：
 * MySQL 负责知识元数据，Elasticsearch 负责向量索引与语义检索，这是企业项目里最稳的分层方式之一。
 */
@Service
public class KnowledgeApplicationService {

    /*
     * 日志记录器。
     *
     * 说明：
     * 用于记录 RAG 是否命中以及关闭时是否静默跳过。
     */
    private static final Logger log = LoggerFactory.getLogger(KnowledgeApplicationService.class);

    private final EmbeddingDocumentMapper embeddingDocumentMapper;
    private final KnowledgeChunkMapper knowledgeChunkMapper;
    private final AuditLogApplicationService auditLogApplicationService;
    private final KnowledgeRagProperties knowledgeRagProperties;
    private final Optional<VectorStore> vectorStore;
    private final TenantRuntimeConfigService tenantRuntimeConfigService;
    private final ObjectMapper objectMapper;

    public KnowledgeApplicationService(
            EmbeddingDocumentMapper embeddingDocumentMapper,
            KnowledgeChunkMapper knowledgeChunkMapper,
            AuditLogApplicationService auditLogApplicationService,
            KnowledgeRagProperties knowledgeRagProperties,
            Optional<VectorStore> vectorStore,
            TenantRuntimeConfigService tenantRuntimeConfigService,
            ObjectMapper objectMapper
    ) {
        this.embeddingDocumentMapper = embeddingDocumentMapper;
        this.knowledgeChunkMapper = knowledgeChunkMapper;
        this.auditLogApplicationService = auditLogApplicationService;
        this.knowledgeRagProperties = knowledgeRagProperties;
        this.vectorStore = vectorStore;
        this.tenantRuntimeConfigService = tenantRuntimeConfigService;
        this.objectMapper = objectMapper;
    }

    public List<EmbeddingDocumentEntity> listDocuments() {
        LambdaQueryWrapper<EmbeddingDocumentEntity> wrapper = new LambdaQueryWrapper<EmbeddingDocumentEntity>()
                .orderByDesc(EmbeddingDocumentEntity::getId);
        Long tenantId = SecurityUtils.currentTenantId();
        if (tenantId != null) {
            wrapper.eq(EmbeddingDocumentEntity::getTenantId, tenantId);
        }
        return embeddingDocumentMapper.selectList(wrapper);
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
            documentEntity.setTenantId(SecurityUtils.currentTenantId());
            documentEntity.setSourceUri(request.getSourceUri());
            documentEntity.setTemplateCode(request.getTemplateCode());
            documentEntity.setJobRole(request.getJobRole());
            documentEntity.setTagsJson(toJsonValue(normalizeTags(request.getTags())));
            documentEntity.setStatus("ACTIVE");
            embeddingDocumentMapper.insert(documentEntity);
        } else {
            verifyTenantAccess(documentEntity.getTenantId());
            documentEntity.setDocumentType(request.getDocumentType());
            documentEntity.setTitle(request.getTitle());
            documentEntity.setSourceUri(request.getSourceUri());
            documentEntity.setTemplateCode(request.getTemplateCode());
            documentEntity.setJobRole(request.getJobRole());
            documentEntity.setTagsJson(toJsonValue(normalizeTags(request.getTags())));
            embeddingDocumentMapper.updateById(documentEntity);
        }

        List<String> chunks = splitContent(request.getContent());
        List<Document> documents = new ArrayList<>();
        List<String> tags = normalizeTags(request.getTags());

        for (int index = 0; index < chunks.size(); index++) {
            String chunkCode = "chunk-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);

            KnowledgeChunkEntity chunkEntity = new KnowledgeChunkEntity();
            chunkEntity.setChunkCode(chunkCode);
            chunkEntity.setDocumentId(documentEntity.getId());
            chunkEntity.setChunkIndex(index);
            chunkEntity.setChunkText(chunks.get(index));
            Map<String, Object> chunkMetadata = new LinkedHashMap<>();
            chunkMetadata.put("documentCode", documentEntity.getDocumentCode());
            chunkMetadata.put("title", documentEntity.getTitle());
            chunkMetadata.put("documentType", documentEntity.getDocumentType());
            chunkMetadata.put("templateCode", nullSafeText(documentEntity.getTemplateCode()));
            chunkMetadata.put("jobRole", nullSafeText(documentEntity.getJobRole()));
            chunkMetadata.put("tags", tags);
            chunkEntity.setMetadataJson(toJson(chunkMetadata));
            chunkEntity.setStatus("ACTIVE");
            knowledgeChunkMapper.insert(chunkEntity);

            Map<String, Object> vectorMetadata = new LinkedHashMap<>();
            vectorMetadata.put("chunkCode", chunkCode);
            vectorMetadata.put("documentCode", documentEntity.getDocumentCode());
            vectorMetadata.put("title", documentEntity.getTitle());
            vectorMetadata.put("documentType", documentEntity.getDocumentType());
            vectorMetadata.put("templateCode", nullSafeText(documentEntity.getTemplateCode()));
            vectorMetadata.put("jobRole", nullSafeText(documentEntity.getJobRole()));
            vectorMetadata.put("tags", tags);
            documents.add(new Document(
                    chunks.get(index),
                    vectorMetadata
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

        /* 应用租户级 KNOWLEDGE_POLICY 策略 */
        Map<String, Object> knowledgePolicy = tenantRuntimeConfigService.getKnowledgePolicy();
        int topK = applyKnowledgePolicyTopK(request.getTopK(), knowledgePolicy);

        List<Document> documents = vectorStore.get().similaritySearch(SearchRequest.builder()
                .query(request.getQuery())
                .topK(topK)
                .build());

        List<KnowledgeSearchResultItem> results = new ArrayList<>();
        for (Document document : documents) {
            if (!matchesFilters(document, request.getTemplateCode(), request.getJobRole(), normalizeTags(request.getTags()))) {
                continue;
            }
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

    /*
     * 为 AI 主链路执行知识增强检索。
     *
     * @param query 检索查询词
     * @param topK 返回条数
     * @return 知识结果列表
     */
    public List<KnowledgeSearchResultItem> searchForAugmentation(String query, int topK) {
        return searchForAugmentation(new KnowledgeAugmentationQuery(query, topK, null, null, List.of()));
    }

    /*
     * 为 AI 主链路执行带源过滤的知识增强检索。
     *
     * @param augmentationQuery 增强查询对象
     * @return 知识结果列表
     */
    public List<KnowledgeSearchResultItem> searchForAugmentation(KnowledgeAugmentationQuery augmentationQuery) {
        /* RAG 未启用时静默回空，保证主链路可用性优先。 */
        boolean ragEnabled = tenantRuntimeConfigService.isTenantRagEnabled(knowledgeRagProperties.isEnabled());
        if (!ragEnabled) {
            log.info("rag.augmentation.skip reason=disabled");
            return List.of();
        }

        /* VectorStore 缺失时也回空，避免影响面试主链路。 */
        if (vectorStore.isEmpty()) {
            log.warn("rag.augmentation.skip reason=vector_store_missing");
            return List.of();
        }

        /* 查询词为空时没有必要执行向量检索。 */
        if (augmentationQuery == null || augmentationQuery.query() == null || augmentationQuery.query().isBlank()) {
            return List.of();
        }

        /* 复用既有搜索能力，统一输出 DTO。 */
        KnowledgeSearchRequest request = new KnowledgeSearchRequest();
        request.setQuery(augmentationQuery.query());
        request.setTopK(augmentationQuery.topK());
        request.setTemplateCode(augmentationQuery.templateCode());
        request.setJobRole(augmentationQuery.jobRole());
        request.setTags(augmentationQuery.tags());
        List<KnowledgeSearchResultItem> results = search(request);
        log.info(
                "rag.augmentation.hit queryLength={} topK={} actual={} templateCode={} jobRole={} tags={}",
                augmentationQuery.query().length(),
                augmentationQuery.topK(),
                results.size(),
                augmentationQuery.templateCode(),
                augmentationQuery.jobRole(),
                normalizeTags(augmentationQuery.tags())
        );
        return results;
    }

    /*
     * 判断知识结果是否满足来源过滤条件。
     *
     * @param document 向量检索结果
     * @param templateCode 模板编码过滤
     * @param jobRole 岗位过滤
     * @param requiredTags 标签过滤
     * @return 是否命中
     */
    private boolean matchesFilters(Document document, String templateCode, String jobRole, List<String> requiredTags) {
        /* 模板过滤不匹配时直接排除。 */
        if (templateCode != null && !templateCode.isBlank()) {
            String metadataTemplateCode = String.valueOf(document.getMetadata().getOrDefault("templateCode", ""));
            if (!templateCode.equalsIgnoreCase(metadataTemplateCode)) {
                return false;
            }
        }

        /* 岗位过滤不匹配时直接排除。 */
        if (jobRole != null && !jobRole.isBlank()) {
            String metadataJobRole = String.valueOf(document.getMetadata().getOrDefault("jobRole", ""));
            if (!jobRole.equalsIgnoreCase(metadataJobRole)) {
                return false;
            }
        }

        /* 标签过滤要求文档至少包含所有指定标签。 */
        if (requiredTags != null && !requiredTags.isEmpty()) {
            Set<String> actualTags = extractTags(document.getMetadata().get("tags"));
            for (String requiredTag : requiredTags) {
                if (!actualTags.contains(requiredTag.toLowerCase())) {
                    return false;
                }
            }
        }
        return true;
    }

    /*
     * 标准化标签列表。
     *
     * @param tags 原始标签列表
     * @return 标准化标签列表
     */
    private List<String> normalizeTags(List<String> tags) {
        /* 去重、去空白并统一小写，保持过滤稳定。 */
        if (tags == null || tags.isEmpty()) {
            return List.of();
        }
        return tags.stream()
                .filter(item -> item != null && !item.isBlank())
                .map(item -> item.trim().toLowerCase())
                .distinct()
                .toList();
    }

    /*
     * 从元数据里提取标签集合。
     *
     * @param rawTags 原始标签对象
     * @return 标签集合
     */
    private Set<String> extractTags(Object rawTags) {
        /* 支持 List 和单值两种元数据形态。 */
        if (rawTags instanceof List<?> list) {
            return list.stream()
                    .map(String::valueOf)
                    .map(item -> item.trim().toLowerCase())
                    .collect(Collectors.toCollection(LinkedHashSet::new));
        }
        if (rawTags == null) {
            return Set.of();
        }
        return Set.of(String.valueOf(rawTags).trim().toLowerCase());
    }

    /*
     * 输出非空文本。
     *
     * @param value 原始值
     * @return 文本值
     */
    private String nullSafeText(String value) {
        /* null 统一转空串，避免元数据里出现 null。 */
        return value == null ? "" : value;
    }

    /*
     * 校验租户访问权限。
     *
     * @param entityTenantId 数据所属租户
     */
    private void verifyTenantAccess(Long entityTenantId) {
        /* 当前租户存在且和数据所属租户不一致时拒绝访问。 */
        Long currentTenantId = SecurityUtils.currentTenantId();
        if (currentTenantId != null && entityTenantId != null && !currentTenantId.equals(entityTenantId)) {
            throw new BusinessException("TENANT_ACCESS_DENIED", "不能访问其他租户的数据", HttpStatus.FORBIDDEN);
        }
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
        return toJsonValue(value);
    }

    /*
     * 序列化任意 JSON 值。
     *
     * @param value 任意值
     * @return JSON 文本
     */
    private String toJsonValue(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new BusinessException("INTERNAL_ERROR", "知识元数据序列化失败", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /*
     * 应用租户级 KNOWLEDGE_POLICY 中的 topK 策略。
     *
     * @param requestTopK 请求中的 topK
     * @param knowledgePolicy 知识策略 Map
     * @return 实际使用的 topK
     */
    private int applyKnowledgePolicyTopK(int requestTopK, Map<String, Object> knowledgePolicy) {
        if (knowledgePolicy == null || knowledgePolicy.isEmpty()) {
            return requestTopK;
        }

        Object topKObj = knowledgePolicy.get("topK");
        if (topKObj instanceof Number policyTopK) {
            /* 策略 topK 和请求 topK 取较小值，避免超出租户配额 */
            return Math.min(requestTopK, policyTopK.intValue());
        }

        return requestTopK;
    }
}
