package org.example.ai_interview.rbac.interfaces;

import jakarta.validation.Valid;
import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.common.dto.AdminPageQuery;
import org.example.ai_interview.common.dto.BatchIdsRequest;
import org.example.ai_interview.common.dto.BatchStatusUpdateRequest;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.security.SecurityUtils;
import org.example.ai_interview.common.util.AdminViewMapper;
import org.example.ai_interview.rbac.application.MenuApplicationService;
import org.example.ai_interview.rbac.domain.MenuEntity;
import org.example.ai_interview.rbac.interfaces.dto.MenuResponse;
import org.example.ai_interview.rbac.interfaces.dto.MenuRouteResponse;
import org.example.ai_interview.rbac.interfaces.dto.MenuUpsertRequest;
import org.example.ai_interview.rbac.interfaces.dto.RoleMenuAssignRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/*
 * 菜单后台接口。
 *
 * CTO 视角：
 * 菜单接口同时服务后台菜单管理和动态路由下发，是企业后台平台化的核心入口之一。
 */
@RestController
public class MenuController {

    private final MenuApplicationService menuApplicationService;

    public MenuController(MenuApplicationService menuApplicationService) {
        this.menuApplicationService = menuApplicationService;
    }

    @GetMapping("/api/v1/admin/menus")
    public ApiResponse<PageResponse<MenuResponse>> listMenus(@Valid @ModelAttribute AdminPageQuery query) {
        PageResponse<MenuEntity> page = menuApplicationService.listMenus(query);
        PageResponse<MenuResponse> response = new PageResponse<>();
        response.setPage(page.getPage());
        response.setPageSize(page.getPageSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getItems().stream().map(AdminViewMapper::toMenuResponse).toList());
        return ApiResponse.success(response);
    }

    @GetMapping("/api/v1/admin/menus/tree")
    public ApiResponse<List<MenuResponse>> menuTree() {
        return ApiResponse.success(AdminViewMapper.toMenuTreeResponse(menuApplicationService.listMenuTree()));
    }

    @GetMapping("/api/v1/admin/menus/{id}")
    public ApiResponse<MenuResponse> getMenu(@PathVariable Long id) {
        return ApiResponse.success(AdminViewMapper.toMenuResponse(menuApplicationService.getMenu(id)));
    }

    @PostMapping("/api/v1/admin/menus")
    public ApiResponse<MenuResponse> createMenu(@Valid @RequestBody MenuUpsertRequest request) {
        return ApiResponse.success(AdminViewMapper.toMenuResponse(menuApplicationService.createMenu(request)));
    }

    @PutMapping("/api/v1/admin/menus/{id}")
    public ApiResponse<MenuResponse> updateMenu(@PathVariable Long id, @Valid @RequestBody MenuUpsertRequest request) {
        return ApiResponse.success(AdminViewMapper.toMenuResponse(menuApplicationService.updateMenu(id, request)));
    }

    @DeleteMapping("/api/v1/admin/menus/{id}")
    public ApiResponse<Map<String, Object>> deleteMenu(@PathVariable Long id) {
        menuApplicationService.deleteMenu(id);
        return ApiResponse.success(Map.of("deleted", true, "id", id));
    }

    @PatchMapping("/api/v1/admin/menus/status")
    public ApiResponse<Map<String, Object>> updateMenuStatus(@Valid @RequestBody BatchStatusUpdateRequest request) {
        menuApplicationService.updateMenuStatus(request.getIds(), request.getStatus());
        return ApiResponse.success(Map.of("updated", true, "ids", request.getIds()));
    }

    @DeleteMapping("/api/v1/admin/menus")
    public ApiResponse<Map<String, Object>> deleteMenus(@Valid @RequestBody BatchIdsRequest request) {
        menuApplicationService.deleteMenus(request.getIds());
        return ApiResponse.success(Map.of("deleted", true, "ids", request.getIds()));
    }

    @PostMapping("/api/v1/admin/roles/{id}/menus")
    public ApiResponse<Map<String, Object>> assignMenus(@PathVariable Long id, @Valid @RequestBody RoleMenuAssignRequest request) {
        menuApplicationService.assignMenus(id, request.getMenuCodes());
        return ApiResponse.success(Map.of("updated", true, "id", id));
    }

    @GetMapping("/api/v1/admin/routes/current")
    public ApiResponse<List<MenuRouteResponse>> currentRoutes() {
        return ApiResponse.success(menuApplicationService.currentRoutes(SecurityUtils.currentUsername()));
    }
}
