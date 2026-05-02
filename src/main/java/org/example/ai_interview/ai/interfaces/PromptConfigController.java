package org.example.ai_interview.ai.interfaces;

import jakarta.validation.Valid;
import org.example.ai_interview.ai.application.PromptConfigApplicationService;
import org.example.ai_interview.ai.domain.PromptConfigEntity;
import org.example.ai_interview.ai.interfaces.dto.PromptConfigPageQuery;
import org.example.ai_interview.ai.interfaces.dto.PromptConfigUpsertRequest;
import org.example.ai_interview.ai.interfaces.dto.PromptConfigResponse;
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
 * Prompt 配置后台接口。
 */
@RestController
public class PromptConfigController {

    private final PromptConfigApplicationService promptConfigApplicationService;

    public PromptConfigController(PromptConfigApplicationService promptConfigApplicationService) {
        this.promptConfigApplicationService = promptConfigApplicationService;
    }

    @GetMapping("/api/v1/admin/prompt-configs")
    public ApiResponse<PageResponse<PromptConfigResponse>> listPromptConfigs(@Valid @ModelAttribute PromptConfigPageQuery query) {
        PageResponse<PromptConfigEntity> page = promptConfigApplicationService.listPromptConfigs(query);
        PageResponse<PromptConfigResponse> response = new PageResponse<>();
        response.setPage(page.getPage());
        response.setPageSize(page.getPageSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getItems().stream().map(AdminViewMapper::toPromptResponse).toList());
        return ApiResponse.success(response);
    }

    @GetMapping("/api/v1/admin/prompt-configs/{id}")
    public ApiResponse<PromptConfigResponse> getPromptConfig(@PathVariable Long id) {
        return ApiResponse.success(AdminViewMapper.toPromptResponse(promptConfigApplicationService.getPromptConfig(id)));
    }

    @PostMapping("/api/v1/admin/prompt-configs")
    public ApiResponse<PromptConfigResponse> createPromptConfig(@Valid @RequestBody PromptConfigUpsertRequest request) {
        return ApiResponse.success(AdminViewMapper.toPromptResponse(promptConfigApplicationService.createPromptConfig(request)));
    }

    @PutMapping("/api/v1/admin/prompt-configs/{id}")
    public ApiResponse<PromptConfigResponse> updatePromptConfig(@PathVariable Long id, @Valid @RequestBody PromptConfigUpsertRequest request) {
        return ApiResponse.success(AdminViewMapper.toPromptResponse(promptConfigApplicationService.updatePromptConfig(id, request)));
    }

    @DeleteMapping("/api/v1/admin/prompt-configs/{id}")
    public ApiResponse<Map<String, Object>> deletePromptConfig(@PathVariable Long id) {
        promptConfigApplicationService.deletePromptConfig(id);
        return ApiResponse.success(Map.of("deleted", true, "id", id));
    }

    @PatchMapping("/api/v1/admin/prompt-configs/status")
    public ApiResponse<Map<String, Object>> updatePromptConfigStatus(@Valid @RequestBody BatchStatusUpdateRequest request) {
        promptConfigApplicationService.updatePromptConfigStatus(request.getIds(), request.getStatus());
        return ApiResponse.success(Map.of("updated", true, "ids", request.getIds()));
    }

    @DeleteMapping("/api/v1/admin/prompt-configs")
    public ApiResponse<Map<String, Object>> deletePromptConfigs(@Valid @RequestBody BatchIdsRequest request) {
        promptConfigApplicationService.deletePromptConfigs(request.getIds());
        return ApiResponse.success(Map.of("deleted", true, "ids", request.getIds()));
    }
}
