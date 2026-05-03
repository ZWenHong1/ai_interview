package org.example.ai_interview.candidate.interfaces;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.ai_interview.candidate.application.CandidateApplicationService;
import org.example.ai_interview.candidate.domain.CandidateEntity;
import org.example.ai_interview.candidate.interfaces.dto.CandidatePageQuery;
import org.example.ai_interview.candidate.interfaces.dto.CandidateResponse;
import org.example.ai_interview.candidate.interfaces.dto.CandidateUpsertRequest;
import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.common.dto.BatchIdsRequest;
import org.example.ai_interview.common.dto.BatchStatusUpdateRequest;
import org.example.ai_interview.common.dto.PageResponse;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/*
 * 候选人管理 REST 接口。
 *
 * CTO 视角：
 * 候选人管理是面试系统的核心入口，支持完整的 CRUD 操作和状态管理。
 */
@Tag(name = "候选人管理", description = "候选人信息的增删改查操作")
@RestController
@RequestMapping("/api/v1/admin/candidates")
public class CandidateController {

    private final CandidateApplicationService candidateApplicationService;

    public CandidateController(CandidateApplicationService candidateApplicationService) {
        this.candidateApplicationService = candidateApplicationService;
    }

    @Operation(summary = "分页查询候选人列表")
    @GetMapping
    public ApiResponse<PageResponse<CandidateResponse>> listCandidates(@Valid @ModelAttribute CandidatePageQuery query) {
        PageResponse<CandidateEntity> page = candidateApplicationService.listCandidates(query);
        PageResponse<CandidateResponse> response = new PageResponse<>();
        response.setPage(page.getPage());
        response.setPageSize(page.getPageSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getItems().stream().map(this::toResponse).toList());
        return ApiResponse.success(response);
    }

    @Operation(summary = "查询单个候选人详情")
    @GetMapping("/{id}")
    public ApiResponse<CandidateResponse> getCandidate(
            @Parameter(description = "候选人 ID") @PathVariable Long id) {
        return ApiResponse.success(toResponse(candidateApplicationService.getCandidate(id)));
    }

    @Operation(summary = "创建候选人")
    @PostMapping
    public ApiResponse<CandidateResponse> createCandidate(@Valid @RequestBody CandidateUpsertRequest request) {
        return ApiResponse.success(toResponse(candidateApplicationService.createCandidate(request)));
    }

    @Operation(summary = "更新候选人信息")
    @PutMapping("/{id}")
    public ApiResponse<CandidateResponse> updateCandidate(
            @Parameter(description = "候选人 ID") @PathVariable Long id,
            @Valid @RequestBody CandidateUpsertRequest request) {
        return ApiResponse.success(toResponse(candidateApplicationService.updateCandidate(id, request)));
    }

    @Operation(summary = "删除候选人")
    @DeleteMapping("/{id}")
    public ApiResponse<Map<String, Object>> deleteCandidate(
            @Parameter(description = "候选人 ID") @PathVariable Long id) {
        candidateApplicationService.deleteCandidate(id);
        return ApiResponse.success(Map.of("deleted", true, "id", id));
    }

    @Operation(summary = "批量更新候选人状态")
    @PatchMapping("/status")
    public ApiResponse<Map<String, Object>> updateCandidateStatus(@Valid @RequestBody BatchStatusUpdateRequest request) {
        candidateApplicationService.updateCandidateStatus(request.getIds(), request.getStatus());
        return ApiResponse.success(Map.of("updated", true, "ids", request.getIds()));
    }

    @Operation(summary = "批量删除候选人")
    @DeleteMapping
    public ApiResponse<Map<String, Object>> deleteCandidates(@Valid @RequestBody BatchIdsRequest request) {
        candidateApplicationService.deleteCandidates(request.getIds());
        return ApiResponse.success(Map.of("deleted", true, "ids", request.getIds()));
    }

    private CandidateResponse toResponse(CandidateEntity entity) {
        CandidateResponse response = new CandidateResponse();
        response.setId(entity.getId());
        response.setExternalId(entity.getExternalId());
        response.setDisplayName(entity.getDisplayName());
        response.setEmail(entity.getEmail());
        response.setPhone(entity.getPhone());
        response.setResumeUrl(entity.getResumeUrl());
        response.setStatus(entity.getStatus());
        response.setOrganizationId(entity.getOrganizationId());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }
}
