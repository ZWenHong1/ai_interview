package org.example.ai_interview.question.interfaces;

import jakarta.validation.Valid;
import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.common.dto.BatchIdsRequest;
import org.example.ai_interview.common.dto.BatchStatusUpdateRequest;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.util.AdminViewMapper;
import org.example.ai_interview.question.application.InterviewTemplateAdminApplicationService;
import org.example.ai_interview.question.domain.InterviewTemplateEntity;
import org.example.ai_interview.question.interfaces.dto.InterviewTemplatePageQuery;
import org.example.ai_interview.question.interfaces.dto.InterviewTemplateResponse;
import org.example.ai_interview.question.interfaces.dto.InterviewTemplateUpsertRequest;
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
 * 模板后台接口。
 */
@RestController
public class InterviewTemplateAdminController {

    private final InterviewTemplateAdminApplicationService interviewTemplateAdminApplicationService;

    public InterviewTemplateAdminController(InterviewTemplateAdminApplicationService interviewTemplateAdminApplicationService) {
        this.interviewTemplateAdminApplicationService = interviewTemplateAdminApplicationService;
    }

    @GetMapping("/api/v1/admin/interview-templates")
    public ApiResponse<PageResponse<InterviewTemplateResponse>> listTemplates(@Valid @ModelAttribute InterviewTemplatePageQuery query) {
        PageResponse<InterviewTemplateEntity> page = interviewTemplateAdminApplicationService.listTemplates(query);
        PageResponse<InterviewTemplateResponse> response = new PageResponse<>();
        response.setPage(page.getPage());
        response.setPageSize(page.getPageSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getItems().stream().map(AdminViewMapper::toTemplateResponse).toList());
        return ApiResponse.success(response);
    }

    @GetMapping("/api/v1/admin/interview-templates/{id}")
    public ApiResponse<InterviewTemplateResponse> getTemplate(@PathVariable Long id) {
        return ApiResponse.success(AdminViewMapper.toTemplateResponse(interviewTemplateAdminApplicationService.getTemplate(id)));
    }

    @PostMapping("/api/v1/admin/interview-templates")
    public ApiResponse<InterviewTemplateResponse> createTemplate(@Valid @RequestBody InterviewTemplateUpsertRequest request) {
        return ApiResponse.success(AdminViewMapper.toTemplateResponse(interviewTemplateAdminApplicationService.createTemplate(request)));
    }

    @PutMapping("/api/v1/admin/interview-templates/{id}")
    public ApiResponse<InterviewTemplateResponse> updateTemplate(@PathVariable Long id, @Valid @RequestBody InterviewTemplateUpsertRequest request) {
        return ApiResponse.success(AdminViewMapper.toTemplateResponse(interviewTemplateAdminApplicationService.updateTemplate(id, request)));
    }

    @DeleteMapping("/api/v1/admin/interview-templates/{id}")
    public ApiResponse<Map<String, Object>> deleteTemplate(@PathVariable Long id) {
        interviewTemplateAdminApplicationService.deleteTemplate(id);
        return ApiResponse.success(Map.of("deleted", true, "id", id));
    }

    @PatchMapping("/api/v1/admin/interview-templates/status")
    public ApiResponse<Map<String, Object>> updateTemplateStatus(@Valid @RequestBody BatchStatusUpdateRequest request) {
        interviewTemplateAdminApplicationService.updateTemplateStatus(request.getIds(), request.getStatus());
        return ApiResponse.success(Map.of("updated", true, "ids", request.getIds()));
    }

    @DeleteMapping("/api/v1/admin/interview-templates")
    public ApiResponse<Map<String, Object>> deleteTemplates(@Valid @RequestBody BatchIdsRequest request) {
        interviewTemplateAdminApplicationService.deleteTemplates(request.getIds());
        return ApiResponse.success(Map.of("deleted", true, "ids", request.getIds()));
    }
}
