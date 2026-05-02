package org.example.ai_interview.rbac.interfaces;

import jakarta.validation.Valid;
import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.common.dto.AdminPageQuery;
import org.example.ai_interview.common.dto.BatchIdsRequest;
import org.example.ai_interview.common.dto.BatchStatusUpdateRequest;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.util.AdminViewMapper;
import org.example.ai_interview.rbac.application.PermissionApplicationService;
import org.example.ai_interview.rbac.domain.PermissionEntity;
import org.example.ai_interview.rbac.interfaces.dto.PermissionResponse;
import org.example.ai_interview.rbac.interfaces.dto.PermissionUpsertRequest;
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
 * 权限后台接口。
 */
@RestController
public class PermissionController {

    private final PermissionApplicationService permissionApplicationService;

    public PermissionController(PermissionApplicationService permissionApplicationService) {
        this.permissionApplicationService = permissionApplicationService;
    }

    @GetMapping("/api/v1/admin/permissions")
    public ApiResponse<PageResponse<PermissionResponse>> listPermissions(@Valid @ModelAttribute AdminPageQuery query) {
        PageResponse<PermissionEntity> page = permissionApplicationService.listPermissions(query);
        PageResponse<PermissionResponse> response = new PageResponse<>();
        response.setPage(page.getPage());
        response.setPageSize(page.getPageSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getItems().stream().map(AdminViewMapper::toPermissionResponse).toList());
        return ApiResponse.success(response);
    }

    @GetMapping("/api/v1/admin/permissions/{id}")
    public ApiResponse<PermissionResponse> getPermission(@PathVariable Long id) {
        return ApiResponse.success(AdminViewMapper.toPermissionResponse(permissionApplicationService.getPermission(id)));
    }

    @PostMapping("/api/v1/admin/permissions")
    public ApiResponse<PermissionResponse> createPermission(@Valid @RequestBody PermissionUpsertRequest request) {
        return ApiResponse.success(AdminViewMapper.toPermissionResponse(permissionApplicationService.createPermission(request)));
    }

    @PutMapping("/api/v1/admin/permissions/{id}")
    public ApiResponse<PermissionResponse> updatePermission(@PathVariable Long id, @Valid @RequestBody PermissionUpsertRequest request) {
        return ApiResponse.success(AdminViewMapper.toPermissionResponse(permissionApplicationService.updatePermission(id, request)));
    }

    @DeleteMapping("/api/v1/admin/permissions/{id}")
    public ApiResponse<Map<String, Object>> deletePermission(@PathVariable Long id) {
        permissionApplicationService.deletePermission(id);
        return ApiResponse.success(Map.of("deleted", true, "id", id));
    }

    @PatchMapping("/api/v1/admin/permissions/status")
    public ApiResponse<Map<String, Object>> updatePermissionStatus(@Valid @RequestBody BatchStatusUpdateRequest request) {
        permissionApplicationService.updatePermissionStatus(request.getIds(), request.getStatus());
        return ApiResponse.success(Map.of("updated", true, "ids", request.getIds()));
    }

    @DeleteMapping("/api/v1/admin/permissions")
    public ApiResponse<Map<String, Object>> deletePermissions(@Valid @RequestBody BatchIdsRequest request) {
        permissionApplicationService.deletePermissions(request.getIds());
        return ApiResponse.success(Map.of("deleted", true, "ids", request.getIds()));
    }
}
