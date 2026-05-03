package org.example.ai_interview.prompt.interfaces;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.prompt.application.PromptTemplateApplicationService;
import org.example.ai_interview.prompt.domain.PromptTemplateEntity;
import org.example.ai_interview.prompt.interfaces.dto.PromptRenderRequest;
import org.example.ai_interview.prompt.interfaces.dto.PromptTemplateResponse;
import org.example.ai_interview.prompt.interfaces.dto.PromptTemplateUpsertRequest;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/*
 * Prompt 模板管理 REST 接口。
 *
 * CTO 视角：
 * Prompt 模板支持从数据库动态加载，运营后台可实时更新，无需重启服务。
 */
@Tag(name = "Prompt 模板管理", description = "Prompt 模板的增删改查和渲染")
@RestController
@RequestMapping("/api/v1/admin/prompt-templates")
public class PromptTemplateController {

    private final PromptTemplateApplicationService promptTemplateApplicationService;

    public PromptTemplateController(PromptTemplateApplicationService promptTemplateApplicationService) {
        this.promptTemplateApplicationService = promptTemplateApplicationService;
    }

    @Operation(summary = "分页查询 Prompt 模板列表")
    @GetMapping
    public ApiResponse<PageResponse<PromptTemplateResponse>> listTemplates(
            @Parameter(description = "页码，默认 1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小，默认 10") @RequestParam(defaultValue = "10") int pageSize,
            @Parameter(description = "分类筛选") @RequestParam(required = false) String category
    ) {
        PageResponse<PromptTemplateEntity> entityPage = promptTemplateApplicationService.listTemplates(page, pageSize, category);
        PageResponse<PromptTemplateResponse> response = new PageResponse<>();
        response.setPage(entityPage.getPage());
        response.setPageSize(entityPage.getPageSize());
        response.setTotal(entityPage.getTotal());
        response.setItems(entityPage.getItems().stream().map(this::toResponse).toList());
        return ApiResponse.success(response);
    }

    @Operation(summary = "查询单个 Prompt 模板详情")
    @GetMapping("/{id}")
    public ApiResponse<PromptTemplateResponse> getTemplate(
            @Parameter(description = "模板 ID") @PathVariable Long id) {
        return ApiResponse.success(toResponse(promptTemplateApplicationService.getTemplate(id)));
    }

    @Operation(summary = "创建 Prompt 模板")
    @PostMapping
    public ApiResponse<PromptTemplateResponse> createTemplate(@Valid @RequestBody PromptTemplateUpsertRequest request) {
        PromptTemplateEntity entity = toEntity(request);
        return ApiResponse.success(toResponse(promptTemplateApplicationService.createTemplate(entity)));
    }

    @Operation(summary = "更新 Prompt 模板")
    @PutMapping("/{id}")
    public ApiResponse<PromptTemplateResponse> updateTemplate(
            @Parameter(description = "模板 ID") @PathVariable Long id,
            @Valid @RequestBody PromptTemplateUpsertRequest request) {
        PromptTemplateEntity entity = toEntity(request);
        return ApiResponse.success(toResponse(promptTemplateApplicationService.updateTemplate(id, entity)));
    }

    @Operation(summary = "删除 Prompt 模板")
    @DeleteMapping("/{id}")
    public ApiResponse<Map<String, Object>> deleteTemplate(
            @Parameter(description = "模板 ID") @PathVariable Long id) {
        promptTemplateApplicationService.deleteTemplate(id);
        return ApiResponse.success(Map.of("deleted", true, "id", id));
    }

    @Operation(summary = "渲染 Prompt 模板", description = "根据变量渲染 Prompt 模板")
    @PostMapping("/render")
    public ApiResponse<Map<String, String>> renderTemplate(@Valid @RequestBody PromptRenderRequest request) {
        return ApiResponse.success(promptTemplateApplicationService.renderTemplate(request.getTemplateCode(), request.getVariables()));
    }

    private PromptTemplateResponse toResponse(PromptTemplateEntity entity) {
        PromptTemplateResponse response = new PromptTemplateResponse();
        response.setId(entity.getId());
        response.setTemplateCode(entity.getTemplateCode());
        response.setTemplateName(entity.getTemplateName());
        response.setCategory(entity.getCategory());
        response.setSystemPrompt(entity.getSystemPrompt());
        response.setUserPromptTemplate(entity.getUserPromptTemplate());
        response.setVersion(entity.getVersion());
        response.setStatus(entity.getStatus());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }

    private PromptTemplateEntity toEntity(PromptTemplateUpsertRequest request) {
        PromptTemplateEntity entity = new PromptTemplateEntity();
        entity.setTemplateCode(request.getTemplateCode());
        entity.setTemplateName(request.getTemplateName());
        entity.setCategory(request.getCategory());
        entity.setSystemPrompt(request.getSystemPrompt());
        entity.setUserPromptTemplate(request.getUserPromptTemplate());
        return entity;
    }
}
