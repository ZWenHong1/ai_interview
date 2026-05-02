package org.example.ai_interview.knowledge.interfaces;

import jakarta.validation.Valid;
import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.knowledge.application.KnowledgeApplicationService;
import org.example.ai_interview.knowledge.domain.EmbeddingDocumentEntity;
import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeDocumentUpsertRequest;
import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeSearchRequest;
import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeSearchResultItem;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/*
 * 知识检索接口。
 */
@RestController
public class KnowledgeController {

    private final KnowledgeApplicationService knowledgeApplicationService;

    public KnowledgeController(KnowledgeApplicationService knowledgeApplicationService) {
        this.knowledgeApplicationService = knowledgeApplicationService;
    }

    @GetMapping("/api/v1/admin/knowledge/documents")
    public ApiResponse<List<EmbeddingDocumentEntity>> listDocuments() {
        return ApiResponse.success(knowledgeApplicationService.listDocuments());
    }

    @PostMapping("/api/v1/admin/knowledge/documents")
    public ApiResponse<EmbeddingDocumentEntity> ingestDocument(@Valid @RequestBody KnowledgeDocumentUpsertRequest request) {
        return ApiResponse.success(knowledgeApplicationService.ingestDocument(request));
    }

    @PostMapping("/api/v1/admin/knowledge/search")
    public ApiResponse<List<KnowledgeSearchResultItem>> search(@Valid @RequestBody KnowledgeSearchRequest request) {
        return ApiResponse.success(knowledgeApplicationService.search(request));
    }
}
