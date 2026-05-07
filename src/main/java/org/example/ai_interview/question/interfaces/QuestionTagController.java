package org.example.ai_interview.question.interfaces;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.question.application.QuestionTagApplicationService;
import org.example.ai_interview.question.domain.QuestionTagEntity;
import org.example.ai_interview.question.interfaces.dto.QuestionTagResponse;
import org.example.ai_interview.question.interfaces.dto.QuestionTagUpsertRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/*
 * 题目标签 REST 接口。
 */
@Tag(name = "题目标签管理", description = "题库标签的增删改查")
@RestController
@RequestMapping("/api/v1/question-tags")
public class QuestionTagController {

    private final QuestionTagApplicationService questionTagApplicationService;

    public QuestionTagController(QuestionTagApplicationService questionTagApplicationService) {
        this.questionTagApplicationService = questionTagApplicationService;
    }

    @Operation(summary = "分页查询标签")
    @GetMapping
    public ApiResponse<PageResponse<QuestionTagResponse>> listTags(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int pageSize,
            @Parameter(description = "标签分组筛选") @RequestParam(required = false) String tagGroup) {
        PageResponse<QuestionTagEntity> entityPage = questionTagApplicationService.listTags(page, pageSize, tagGroup);
        PageResponse<QuestionTagResponse> response = new PageResponse<>();
        response.setPage(entityPage.getPage());
        response.setPageSize(entityPage.getPageSize());
        response.setTotal(entityPage.getTotal());
        response.setItems(entityPage.getItems().stream().map(this::toResponse).toList());
        return ApiResponse.success(response);
    }

    @Operation(summary = "查询所有标签")
    @GetMapping("/all")
    public ApiResponse<List<QuestionTagResponse>> listAllTags() {
        return ApiResponse.success(questionTagApplicationService.listAllTags().stream()
                .map(this::toResponse).toList());
    }

    @Operation(summary = "查询单个标签")
    @GetMapping("/{id}")
    public ApiResponse<QuestionTagResponse> getTag(@PathVariable Long id) {
        return ApiResponse.success(toResponse(questionTagApplicationService.getTag(id)));
    }

    @Operation(summary = "创建标签")
    @PostMapping
    public ApiResponse<QuestionTagResponse> createTag(@Valid @RequestBody QuestionTagUpsertRequest request) {
        QuestionTagEntity entity = new QuestionTagEntity();
        entity.setTagCode(request.getTagCode());
        entity.setTagName(request.getTagName());
        entity.setTagGroup(request.getTagGroup());
        return ApiResponse.success(toResponse(questionTagApplicationService.createTag(entity)));
    }

    @Operation(summary = "更新标签")
    @PutMapping("/{id}")
    public ApiResponse<QuestionTagResponse> updateTag(
            @PathVariable Long id,
            @Valid @RequestBody QuestionTagUpsertRequest request) {
        QuestionTagEntity entity = new QuestionTagEntity();
        entity.setTagName(request.getTagName());
        entity.setTagGroup(request.getTagGroup());
        return ApiResponse.success(toResponse(questionTagApplicationService.updateTag(id, entity)));
    }

    @Operation(summary = "删除标签")
    @DeleteMapping("/{id}")
    public ApiResponse<Map<String, Object>> deleteTag(@PathVariable Long id) {
        questionTagApplicationService.deleteTag(id);
        return ApiResponse.success(Map.of("deleted", true, "id", id));
    }

    private QuestionTagResponse toResponse(QuestionTagEntity entity) {
        QuestionTagResponse response = new QuestionTagResponse();
        response.setId(entity.getId());
        response.setTagCode(entity.getTagCode());
        response.setTagName(entity.getTagName());
        response.setTagGroup(entity.getTagGroup());
        response.setCreatedAt(entity.getCreatedAt());
        return response;
    }
}
