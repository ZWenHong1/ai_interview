package org.example.ai_interview.tenant.interfaces;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.tenant.application.TenantConfigApplicationService;
import org.example.ai_interview.tenant.domain.TenantConfigEntity;
import org.example.ai_interview.tenant.interfaces.dto.TenantConfigResponse;
import org.example.ai_interview.tenant.interfaces.dto.TenantConfigUpsertRequest;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/*
 * 租户配置管理 REST 接口。
 *
 * CTO 视角：
 * 租户配置是 SaaS 平台化的核心入口，支撑租户级 AI 策略、Prompt 策略、知识策略等运行时配置。
 */
@Tag(name = "租户配置管理", description = "租户级策略配置的增删改查")
@RestController
@RequestMapping("/api/v1/admin/tenant-configs")
public class TenantConfigController {

    private final TenantConfigApplicationService tenantConfigApplicationService;

    public TenantConfigController(TenantConfigApplicationService tenantConfigApplicationService) {
        this.tenantConfigApplicationService = tenantConfigApplicationService;
    }

    @Operation(summary = "分页查询租户配置")
    @GetMapping
    public ApiResponse<PageResponse<TenantConfigResponse>> listConfigs(
            @Parameter(description = "租户 ID") @RequestParam Long tenantId,
            @Parameter(description = "页码，默认 1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小，默认 10") @RequestParam(defaultValue = "10") int pageSize
    ) {
        PageResponse<TenantConfigEntity> entityPage = tenantConfigApplicationService.listConfigs(tenantId, page, pageSize);
        PageResponse<TenantConfigResponse> response = new PageResponse<>();
        response.setPage(entityPage.getPage());
        response.setPageSize(entityPage.getPageSize());
        response.setTotal(entityPage.getTotal());
        response.setItems(entityPage.getItems().stream().map(this::toResponse).toList());
        return ApiResponse.success(response);
    }

    @Operation(summary = "查询单个租户配置详情")
    @GetMapping("/{id}")
    public ApiResponse<TenantConfigResponse> getConfig(
            @Parameter(description = "配置 ID") @PathVariable Long id) {
        return ApiResponse.success(toResponse(tenantConfigApplicationService.getConfig(id)));
    }

    @Operation(summary = "创建或更新租户配置")
    @PostMapping
    public ApiResponse<TenantConfigResponse> upsertConfig(
            @Parameter(description = "租户 ID") @RequestParam Long tenantId,
            @Valid @RequestBody TenantConfigUpsertRequest request) {
        return ApiResponse.success(toResponse(
                tenantConfigApplicationService.upsertConfig(
                        tenantId,
                        request.getConfigCode(),
                        request.getConfigName(),
                        request.getConfigValueJson()
                )
        ));
    }

    @Operation(summary = "删除租户配置")
    @DeleteMapping("/{id}")
    public ApiResponse<Map<String, Object>> deleteConfig(
            @Parameter(description = "配置 ID") @PathVariable Long id) {
        tenantConfigApplicationService.deleteConfig(id);
        return ApiResponse.success(Map.of("deleted", true, "id", id));
    }

    private TenantConfigResponse toResponse(TenantConfigEntity entity) {
        TenantConfigResponse response = new TenantConfigResponse();
        response.setId(entity.getId());
        response.setTenantId(entity.getTenantId());
        response.setConfigCode(entity.getConfigCode());
        response.setConfigName(entity.getConfigName());
        response.setConfigValueJson(entity.getConfigValueJson());
        response.setStatus(entity.getStatus());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }
}
