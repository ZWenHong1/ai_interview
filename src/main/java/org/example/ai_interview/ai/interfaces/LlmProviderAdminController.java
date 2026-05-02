package org.example.ai_interview.ai.interfaces;

import jakarta.validation.Valid;
import org.example.ai_interview.ai.application.LlmProviderConfigAdminApplicationService;
import org.example.ai_interview.ai.domain.LlmProviderConfigEntity;
import org.example.ai_interview.ai.interfaces.dto.LlmProviderConfigPageQuery;
import org.example.ai_interview.ai.interfaces.dto.LlmProviderConfigResponse;
import org.example.ai_interview.ai.interfaces.dto.LlmProviderConfigUpsertRequest;
import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.common.dto.BatchIdsRequest;
import org.example.ai_interview.common.dto.BatchStatusUpdateRequest;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.util.AdminViewMapper;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/*
 * Provider 配置后台接口。
 */
@RestController
public class LlmProviderAdminController {

    private final LlmProviderConfigAdminApplicationService llmProviderConfigAdminApplicationService;

    public LlmProviderAdminController(LlmProviderConfigAdminApplicationService llmProviderConfigAdminApplicationService) {
        this.llmProviderConfigAdminApplicationService = llmProviderConfigAdminApplicationService;
    }

    @GetMapping("/api/v1/admin/llm-provider-configs")
    public ApiResponse<PageResponse<LlmProviderConfigResponse>> listProviderConfigs(@Valid @ModelAttribute LlmProviderConfigPageQuery query) {
        PageResponse<LlmProviderConfigEntity> page = llmProviderConfigAdminApplicationService.listProviderConfigs(query);
        PageResponse<LlmProviderConfigResponse> response = new PageResponse<>();
        response.setPage(page.getPage());
        response.setPageSize(page.getPageSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getItems().stream().map(AdminViewMapper::toProviderResponse).toList());
        return ApiResponse.success(response);
    }

    @GetMapping("/api/v1/admin/llm-provider-configs/{id}")
    public ApiResponse<LlmProviderConfigResponse> getProviderConfig(@PathVariable Long id) {
        return ApiResponse.success(AdminViewMapper.toProviderResponse(llmProviderConfigAdminApplicationService.getProviderConfig(id)));
    }

    @PostMapping("/api/v1/admin/llm-provider-configs")
    public ApiResponse<LlmProviderConfigResponse> createProviderConfig(@Valid @RequestBody LlmProviderConfigUpsertRequest request) {
        return ApiResponse.success(AdminViewMapper.toProviderResponse(llmProviderConfigAdminApplicationService.createProviderConfig(request)));
    }

    @PutMapping("/api/v1/admin/llm-provider-configs/{id}")
    public ApiResponse<LlmProviderConfigResponse> updateProviderConfig(@PathVariable Long id, @Valid @RequestBody LlmProviderConfigUpsertRequest request) {
        return ApiResponse.success(AdminViewMapper.toProviderResponse(llmProviderConfigAdminApplicationService.updateProviderConfig(id, request)));
    }

    @DeleteMapping("/api/v1/admin/llm-provider-configs/{id}")
    public ApiResponse<Map<String, Object>> deleteProviderConfig(@PathVariable Long id) {
        llmProviderConfigAdminApplicationService.deleteProviderConfig(id);
        return ApiResponse.success(Map.of("deleted", true, "id", id));
    }

    @PatchMapping("/api/v1/admin/llm-provider-configs/status")
    public ApiResponse<Map<String, Object>> updateProviderConfigStatus(@Valid @RequestBody BatchStatusUpdateRequest request) {
        llmProviderConfigAdminApplicationService.updateProviderConfigStatus(request.getIds(), request.getStatus());
        return ApiResponse.success(Map.of("updated", true, "ids", request.getIds()));
    }

    @DeleteMapping("/api/v1/admin/llm-provider-configs")
    public ApiResponse<Map<String, Object>> deleteProviderConfigs(@Valid @RequestBody BatchIdsRequest request) {
        llmProviderConfigAdminApplicationService.deleteProviderConfigs(request.getIds());
        return ApiResponse.success(Map.of("deleted", true, "ids", request.getIds()));
    }
}
