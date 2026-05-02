package org.example.ai_interview.enterprise.interfaces;

import jakarta.validation.Valid;
import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.common.dto.AdminPageQuery;
import org.example.ai_interview.common.dto.BatchIdsRequest;
import org.example.ai_interview.common.dto.BatchStatusUpdateRequest;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.util.AdminViewMapper;
import org.example.ai_interview.enterprise.application.OrganizationApplicationService;
import org.example.ai_interview.enterprise.domain.OrganizationEntity;
import org.example.ai_interview.enterprise.interfaces.dto.OrganizationResponse;
import org.example.ai_interview.enterprise.interfaces.dto.OrganizationUpsertRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/*
 * 企业组织接口。
 */
@RestController
public class OrganizationController {

    private final OrganizationApplicationService organizationApplicationService;

    public OrganizationController(OrganizationApplicationService organizationApplicationService) {
        this.organizationApplicationService = organizationApplicationService;
    }

    @GetMapping("/api/v1/enterprise/organizations")
    public ApiResponse<PageResponse<OrganizationResponse>> listOrganizations(@Valid @ModelAttribute AdminPageQuery query) {
        PageResponse<OrganizationEntity> page = organizationApplicationService.listOrganizations(query);
        PageResponse<OrganizationResponse> response = new PageResponse<>();
        response.setPage(page.getPage());
        response.setPageSize(page.getPageSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getItems().stream().map(AdminViewMapper::toOrganizationResponse).toList());
        return ApiResponse.success(response);
    }

    @GetMapping("/api/v1/enterprise/organizations/{id}")
    public ApiResponse<OrganizationResponse> getOrganization(@PathVariable Long id) {
        return ApiResponse.success(AdminViewMapper.toOrganizationResponse(organizationApplicationService.getOrganization(id)));
    }

    @PostMapping("/api/v1/enterprise/organizations")
    public ApiResponse<OrganizationResponse> createOrganization(@Valid @RequestBody OrganizationUpsertRequest request) {
        return ApiResponse.success(AdminViewMapper.toOrganizationResponse(organizationApplicationService.createOrganization(request)));
    }

    @PutMapping("/api/v1/enterprise/organizations/{id}")
    public ApiResponse<OrganizationResponse> updateOrganization(@PathVariable Long id, @Valid @RequestBody OrganizationUpsertRequest request) {
        return ApiResponse.success(AdminViewMapper.toOrganizationResponse(organizationApplicationService.updateOrganization(id, request)));
    }

    @DeleteMapping("/api/v1/enterprise/organizations/{id}")
    public ApiResponse<Map<String, Object>> deleteOrganization(@PathVariable Long id) {
        organizationApplicationService.deleteOrganization(id);
        return ApiResponse.success(Map.of("deleted", true, "id", id));
    }

    @PatchMapping("/api/v1/enterprise/organizations/status")
    public ApiResponse<Map<String, Object>> updateOrganizationStatus(@Valid @RequestBody BatchStatusUpdateRequest request) {
        organizationApplicationService.updateOrganizationStatus(request.getIds(), request.getStatus());
        return ApiResponse.success(Map.of("updated", true, "ids", request.getIds()));
    }

    @DeleteMapping("/api/v1/enterprise/organizations")
    public ApiResponse<Map<String, Object>> deleteOrganizations(@Valid @RequestBody BatchIdsRequest request) {
        organizationApplicationService.deleteOrganizations(request.getIds());
        return ApiResponse.success(Map.of("deleted", true, "ids", request.getIds()));
    }
}
