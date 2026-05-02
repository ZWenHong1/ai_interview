package org.example.ai_interview.user.interfaces;

import jakarta.validation.Valid;
import org.example.ai_interview.auth.domain.UserEntity;
import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.common.dto.AdminPageQuery;
import org.example.ai_interview.common.dto.BatchIdsRequest;
import org.example.ai_interview.common.dto.BatchStatusUpdateRequest;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.util.AdminViewMapper;
import org.example.ai_interview.user.application.UserAdminApplicationService;
import org.example.ai_interview.user.interfaces.dto.UserAdminResponse;
import org.example.ai_interview.user.interfaces.dto.UserPageQuery;
import org.example.ai_interview.user.interfaces.dto.UserUpsertRequest;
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
 * 用户后台接口。
 */
@RestController
public class UserAdminController {

    private final UserAdminApplicationService userAdminApplicationService;

    public UserAdminController(UserAdminApplicationService userAdminApplicationService) {
        this.userAdminApplicationService = userAdminApplicationService;
    }

    @GetMapping("/api/v1/admin/users")
    public ApiResponse<PageResponse<UserAdminResponse>> listUsers(@Valid @ModelAttribute UserPageQuery query) {
        PageResponse<UserEntity> page = userAdminApplicationService.listUsers(query);
        PageResponse<UserAdminResponse> response = new PageResponse<>();
        response.setPage(page.getPage());
        response.setPageSize(page.getPageSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getItems().stream().map(AdminViewMapper::toUserResponse).toList());
        return ApiResponse.success(response);
    }

    @GetMapping("/api/v1/admin/users/{id}")
    public ApiResponse<UserAdminResponse> getUser(@PathVariable Long id) {
        return ApiResponse.success(AdminViewMapper.toUserResponse(userAdminApplicationService.getUser(id)));
    }

    @PostMapping("/api/v1/admin/users")
    public ApiResponse<UserAdminResponse> createUser(@Valid @RequestBody UserUpsertRequest request) {
        return ApiResponse.success(AdminViewMapper.toUserResponse(userAdminApplicationService.createUser(request)));
    }

    @PutMapping("/api/v1/admin/users/{id}")
    public ApiResponse<UserAdminResponse> updateUser(@PathVariable Long id, @Valid @RequestBody UserUpsertRequest request) {
        return ApiResponse.success(AdminViewMapper.toUserResponse(userAdminApplicationService.updateUser(id, request)));
    }

    @DeleteMapping("/api/v1/admin/users/{id}")
    public ApiResponse<Map<String, Object>> deleteUser(@PathVariable Long id) {
        userAdminApplicationService.deleteUser(id);
        return ApiResponse.success(Map.of("deleted", true, "id", id));
    }

    @PatchMapping("/api/v1/admin/users/status")
    public ApiResponse<Map<String, Object>> updateUserStatus(@Valid @RequestBody BatchStatusUpdateRequest request) {
        userAdminApplicationService.updateUserStatus(request.getIds(), request.getStatus());
        return ApiResponse.success(Map.of("updated", true, "ids", request.getIds()));
    }

    @DeleteMapping("/api/v1/admin/users")
    public ApiResponse<Map<String, Object>> deleteUsers(@Valid @RequestBody BatchIdsRequest request) {
        userAdminApplicationService.deleteUsers(request.getIds());
        return ApiResponse.success(Map.of("deleted", true, "ids", request.getIds()));
    }
}
