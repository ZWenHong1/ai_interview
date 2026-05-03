package org.example.ai_interview.knowledge.interfaces;

import jakarta.validation.Valid;
import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.knowledge.application.KnowledgeApplicationService;
import org.example.ai_interview.knowledge.application.KnowledgeDocumentImportApplicationService;
import org.example.ai_interview.knowledge.domain.EmbeddingDocumentEntity;
import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeDocumentUploadRequest;
import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeDocumentUpsertRequest;
import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeSearchRequest;
import org.example.ai_interview.knowledge.interfaces.dto.KnowledgeSearchResultItem;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/*
 * 知识检索接口。
 */
@RestController
public class KnowledgeController {

    private final KnowledgeApplicationService knowledgeApplicationService;
    private final KnowledgeDocumentImportApplicationService knowledgeDocumentImportApplicationService;

    public KnowledgeController(
            KnowledgeApplicationService knowledgeApplicationService,
            KnowledgeDocumentImportApplicationService knowledgeDocumentImportApplicationService
    ) {
        this.knowledgeApplicationService = knowledgeApplicationService;
        this.knowledgeDocumentImportApplicationService = knowledgeDocumentImportApplicationService;
    }

    @GetMapping("/api/v1/admin/knowledge/documents")
    public ApiResponse<List<EmbeddingDocumentEntity>> listDocuments() {
        return ApiResponse.success(knowledgeApplicationService.listDocuments());
    }

    @PostMapping("/api/v1/admin/knowledge/documents")
    public ApiResponse<EmbeddingDocumentEntity> ingestDocument(@Valid @RequestBody KnowledgeDocumentUpsertRequest request) {
        return ApiResponse.success(knowledgeApplicationService.ingestDocument(request));
    }

    /*
     * 上传知识文件并导入。
     *
     * @param documentCode 文档编码
     * @param documentType 文档类型
     * @param title 文档标题
     * @param sourceUri 来源地址
     * @param templateCode 模板编码
     * @param jobRole 岗位
     * @param tags 标签列表
     * @param file 上传文件
     * @return 导入结果
     */
    @PostMapping(path = "/api/v1/admin/knowledge/documents/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<EmbeddingDocumentEntity> uploadDocument(
            @RequestParam String documentCode,
            @RequestParam String documentType,
            @RequestParam String title,
            @RequestParam(required = false) String sourceUri,
            @RequestParam(required = false) String templateCode,
            @RequestParam(required = false) String jobRole,
            @RequestParam(required = false) List<String> tags,
            @RequestParam("file") MultipartFile file
    ) {
        /* 委托应用服务处理文件上传、文本抽取和知识导入编排。 */
        return ApiResponse.success(knowledgeDocumentImportApplicationService.ingestUploadedDocument(
                new KnowledgeDocumentUploadRequest(
                        documentCode,
                        documentType,
                        title,
                        sourceUri,
                        templateCode,
                        jobRole,
                        tags,
                        file
                )
        ));
    }

    @PostMapping("/api/v1/admin/knowledge/search")
    public ApiResponse<List<KnowledgeSearchResultItem>> search(@Valid @RequestBody KnowledgeSearchRequest request) {
        return ApiResponse.success(knowledgeApplicationService.search(request));
    }
}
