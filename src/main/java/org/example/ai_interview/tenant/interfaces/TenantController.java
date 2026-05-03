package org.example.ai_interview.tenant.interfaces;

import jakarta.validation.Valid;
import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.common.dto.AdminPageQuery;
import org.example.ai_interview.common.dto.BatchIdsRequest;
import org.example.ai_interview.common.dto.BatchStatusUpdateRequest;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.util.AdminViewMapper;
import org.example.ai_interview.tenant.application.TenantApplicationService;
import org.example.ai_interview.tenant.domain.TenantEntity;
import org.example.ai_interview.tenant.interfaces.dto.TenantResponse;
import org.example.ai_interview.tenant.interfaces.dto.TenantUpsertRequest;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/*
 * 租户后台接口。
 *
 * CTO 视角：
 * 这是未来 SaaS 平台管理入口的第一版，先把租户主数据和基础生命周期稳定下来。
 */
@RestController
public class TenantController {

    private final TenantApplicationService tenantApplicationService;

    public TenantController(TenantApplicationService tenantApplicationService) {
        this.tenantApplicationService = tenantApplicationService;
    }

    @GetMapping("/api/v1/admin/tenants")
    public ApiResponse<PageResponse<TenantResponse>> listTenants(@Valid @ModelAttribute AdminPageQuery query) {
        PageResponse<TenantEntity> page = tenantApplicationService.listTenants(query);
        PageResponse<TenantResponse> response = new PageResponse<>();
        response.setPage(page.getPage());
        response.setPageSize(page.getPageSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getItems().stream().map(AdminViewMapper::toTenantResponse).toList());
        return ApiResponse.success(response);
    }

    @GetMapping("/api/v1/admin/tenants/{id}")
    public ApiResponse<TenantResponse> getTenant(@PathVariable Long id) {
        return ApiResponse.success(AdminViewMapper.toTenantResponse(tenantApplicationService.getTenant(id)));
    }

    @PostMapping("/api/v1/admin/tenants")
    public ApiResponse<TenantResponse> createTenant(@Valid @RequestBody TenantUpsertRequest request) {
        return ApiResponse.success(AdminViewMapper.toTenantResponse(tenantApplicationService.createTenant(request)));
    }

    @PutMapping("/api/v1/admin/tenants/{id}")
    public ApiResponse<TenantResponse> updateTenant(@PathVariable Long id, @Valid @RequestBody TenantUpsertRequest request) {
        return ApiResponse.success(AdminViewMapper.toTenantResponse(tenantApplicationService.updateTenant(id, request)));
    }

    @DeleteMapping("/api/v1/admin/tenants/{id}")
    public ApiResponse<Map<String, Object>> deleteTenant(@PathVariable Long id) {
        tenantApplicationService.deleteTenant(id);
        return ApiResponse.success(Map.of("deleted", true, "id", id));
    }

    @PatchMapping("/api/v1/admin/tenants/status")
    public ApiResponse<Map<String, Object>> updateTenantStatus(@Valid @RequestBody BatchStatusUpdateRequest request) {
        tenantApplicationService.updateTenantStatus(request.getIds(), request.getStatus());
        return ApiResponse.success(Map.of("updated", true, "ids", request.getIds()));
    }

    @DeleteMapping("/api/v1/admin/tenants")
    public ApiResponse<Map<String, Object>> deleteTenants(@Valid @RequestBody BatchIdsRequest request) {
        tenantApplicationService.deleteTenants(request.getIds());
        return ApiResponse.success(Map.of("deleted", true, "ids", request.getIds()));
    }
}
