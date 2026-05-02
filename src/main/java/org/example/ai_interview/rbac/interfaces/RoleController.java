package org.example.ai_interview.rbac.interfaces;

import jakarta.validation.Valid;
import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.common.dto.AdminPageQuery;
import org.example.ai_interview.common.dto.BatchIdsRequest;
import org.example.ai_interview.common.dto.BatchStatusUpdateRequest;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.util.AdminViewMapper;
import org.example.ai_interview.rbac.application.RoleApplicationService;
import org.example.ai_interview.rbac.domain.RoleEntity;
import org.example.ai_interview.rbac.interfaces.dto.RolePermissionAssignRequest;
import org.example.ai_interview.rbac.interfaces.dto.RoleResponse;
import org.example.ai_interview.rbac.interfaces.dto.RoleUpsertRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/*
 * 角色后台接口。
 */
@RestController
public class RoleController {

    private final RoleApplicationService roleApplicationService;

    public RoleController(RoleApplicationService roleApplicationService) {
        this.roleApplicationService = roleApplicationService;
    }

    @GetMapping("/api/v1/admin/roles")
    public ApiResponse<PageResponse<RoleResponse>> listRoles(@Valid @ModelAttribute AdminPageQuery query) {
        PageResponse<RoleEntity> page = roleApplicationService.listRoles(query);
        PageResponse<RoleResponse> response = new PageResponse<>();
        response.setPage(page.getPage());
        response.setPageSize(page.getPageSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getItems().stream().map(AdminViewMapper::toRoleResponse).toList());
        return ApiResponse.success(response);
    }

    @GetMapping("/api/v1/admin/roles/{id}")
    public ApiResponse<RoleResponse> getRole(@PathVariable Long id) {
        return ApiResponse.success(AdminViewMapper.toRoleResponse(roleApplicationService.getRole(id)));
    }

    @PostMapping("/api/v1/admin/roles")
    public ApiResponse<RoleResponse> createRole(@Valid @RequestBody RoleUpsertRequest request) {
        return ApiResponse.success(AdminViewMapper.toRoleResponse(roleApplicationService.createRole(request)));
    }

    @PutMapping("/api/v1/admin/roles/{id}")
    public ApiResponse<RoleResponse> updateRole(@PathVariable Long id, @Valid @RequestBody RoleUpsertRequest request) {
        return ApiResponse.success(AdminViewMapper.toRoleResponse(roleApplicationService.updateRole(id, request)));
    }

    @DeleteMapping("/api/v1/admin/roles/{id}")
    public ApiResponse<Map<String, Object>> deleteRole(@PathVariable Long id) {
        roleApplicationService.deleteRole(id);
        return ApiResponse.success(Map.of("deleted", true, "id", id));
    }

    @PatchMapping("/api/v1/admin/roles/status")
    public ApiResponse<Map<String, Object>> updateRoleStatus(@Valid @RequestBody BatchStatusUpdateRequest request) {
        roleApplicationService.updateRoleStatus(request.getIds(), request.getStatus());
        return ApiResponse.success(Map.of("updated", true, "ids", request.getIds()));
    }

    @DeleteMapping("/api/v1/admin/roles")
    public ApiResponse<Map<String, Object>> deleteRoles(@Valid @RequestBody BatchIdsRequest request) {
        roleApplicationService.deleteRoles(request.getIds());
        return ApiResponse.success(Map.of("deleted", true, "ids", request.getIds()));
    }

    @PostMapping("/api/v1/admin/roles/{id}/permissions")
    public ApiResponse<Map<String, Object>> assignPermissions(@PathVariable Long id, @Valid @RequestBody RolePermissionAssignRequest request) {
        roleApplicationService.assignPermissions(id, request.getPermissionCodes());
        return ApiResponse.success(Map.of("updated", true, "id", id));
    }
}
