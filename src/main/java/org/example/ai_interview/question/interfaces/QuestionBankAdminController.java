package org.example.ai_interview.question.interfaces;

import jakarta.validation.Valid;
import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.common.dto.BatchIdsRequest;
import org.example.ai_interview.common.dto.BatchStatusUpdateRequest;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.util.AdminViewMapper;
import org.example.ai_interview.question.application.QuestionBankAdminApplicationService;
import org.example.ai_interview.question.domain.QuestionBankEntity;
import org.example.ai_interview.question.interfaces.dto.QuestionBankPageQuery;
import org.example.ai_interview.question.interfaces.dto.QuestionBankResponse;
import org.example.ai_interview.question.interfaces.dto.QuestionBankUpsertRequest;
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
 * 题库后台接口。
 */
@RestController
public class QuestionBankAdminController {

    private final QuestionBankAdminApplicationService questionBankAdminApplicationService;

    public QuestionBankAdminController(QuestionBankAdminApplicationService questionBankAdminApplicationService) {
        this.questionBankAdminApplicationService = questionBankAdminApplicationService;
    }

    @GetMapping("/api/v1/admin/question-banks")
    public ApiResponse<PageResponse<QuestionBankResponse>> listQuestions(@Valid @ModelAttribute QuestionBankPageQuery query) {
        PageResponse<QuestionBankEntity> page = questionBankAdminApplicationService.listQuestions(query);
        PageResponse<QuestionBankResponse> response = new PageResponse<>();
        response.setPage(page.getPage());
        response.setPageSize(page.getPageSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getItems().stream().map(AdminViewMapper::toQuestionResponse).toList());
        return ApiResponse.success(response);
    }

    @GetMapping("/api/v1/admin/question-banks/{id}")
    public ApiResponse<QuestionBankResponse> getQuestion(@PathVariable Long id) {
        return ApiResponse.success(AdminViewMapper.toQuestionResponse(questionBankAdminApplicationService.getQuestion(id)));
    }

    @PostMapping("/api/v1/admin/question-banks")
    public ApiResponse<QuestionBankResponse> createQuestion(@Valid @RequestBody QuestionBankUpsertRequest request) {
        return ApiResponse.success(AdminViewMapper.toQuestionResponse(questionBankAdminApplicationService.createQuestion(request)));
    }

    @PutMapping("/api/v1/admin/question-banks/{id}")
    public ApiResponse<QuestionBankResponse> updateQuestion(@PathVariable Long id, @Valid @RequestBody QuestionBankUpsertRequest request) {
        return ApiResponse.success(AdminViewMapper.toQuestionResponse(questionBankAdminApplicationService.updateQuestion(id, request)));
    }

    @DeleteMapping("/api/v1/admin/question-banks/{id}")
    public ApiResponse<Map<String, Object>> deleteQuestion(@PathVariable Long id) {
        questionBankAdminApplicationService.deleteQuestion(id);
        return ApiResponse.success(Map.of("deleted", true, "id", id));
    }

    @PatchMapping("/api/v1/admin/question-banks/status")
    public ApiResponse<Map<String, Object>> updateQuestionStatus(@Valid @RequestBody BatchStatusUpdateRequest request) {
        questionBankAdminApplicationService.updateQuestionStatus(request.getIds(), request.getStatus());
        return ApiResponse.success(Map.of("updated", true, "ids", request.getIds()));
    }

    @DeleteMapping("/api/v1/admin/question-banks")
    public ApiResponse<Map<String, Object>> deleteQuestions(@Valid @RequestBody BatchIdsRequest request) {
        questionBankAdminApplicationService.deleteQuestions(request.getIds());
        return ApiResponse.success(Map.of("deleted", true, "ids", request.getIds()));
    }
}
