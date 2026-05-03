package org.example.ai_interview.tenant.interfaces;

import jakarta.validation.Valid;
import org.example.ai_interview.auth.interfaces.dto.AuthTokenResponse;
import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.common.security.SecurityUtils;
import org.example.ai_interview.tenant.application.TenantAccessApplicationService;
import org.example.ai_interview.tenant.interfaces.dto.TenantAccessResponse;
import org.example.ai_interview.tenant.interfaces.dto.TenantSwitchRequest;
import org.example.ai_interview.tenant.interfaces.dto.TenantUserAssignRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/*
 * 租户访问接口。
 *
 * CTO 视角：
 * 这里是登录用户和平台管理员使用租户能力的实际入口，不与租户主数据 CRUD 混在同一个控制器里。
 */
@RestController
public class TenantAccessController {

    private final TenantAccessApplicationService tenantAccessApplicationService;

    public TenantAccessController(TenantAccessApplicationService tenantAccessApplicationService) {
        this.tenantAccessApplicationService = tenantAccessApplicationService;
    }

    @GetMapping("/api/v1/auth/tenants")
    public ApiResponse<List<TenantAccessResponse>> accessibleTenants() {
        return ApiResponse.success(tenantAccessApplicationService.listAccessibleTenants(SecurityUtils.currentUsername()));
    }

    @PostMapping("/api/v1/auth/tenants/switch")
    public ApiResponse<AuthTokenResponse> switchTenant(@Valid @RequestBody TenantSwitchRequest request) {
        return ApiResponse.success(tenantAccessApplicationService.switchDefaultTenant(SecurityUtils.currentUsername(), request.getTenantId()));
    }

    @PostMapping("/api/v1/admin/tenants/{tenantId}/users")
    public ApiResponse<Map<String, Object>> assignTenantUsers(@PathVariable Long tenantId, @Valid @RequestBody TenantUserAssignRequest request) {
        tenantAccessApplicationService.assignUsers(tenantId, request.getUserIds(), request.getDefaultUserId());
        return ApiResponse.success(Map.of("updated", true, "tenantId", tenantId));
    }
}
