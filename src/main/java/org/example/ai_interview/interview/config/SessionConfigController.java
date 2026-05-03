package org.example.ai_interview.interview.config;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.interview.config.dto.SessionConfigResponse;
import org.example.ai_interview.interview.config.dto.SessionConfigUpsertRequest;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/*
 * 面试会话配置 REST 接口。
 *
 * CTO 视角：
 * 每个面试会话可以有独立的配置，支持不同岗位、不同级别的定制化面试。
 */
@Tag(name = "面试会话配置", description = "面试会话的个性化配置管理")
@RestController
@RequestMapping("/api/v1/interview-sessions/{sessionId}/config")
public class SessionConfigController {

    private final SessionConfigApplicationService sessionConfigApplicationService;

    public SessionConfigController(SessionConfigApplicationService sessionConfigApplicationService) {
        this.sessionConfigApplicationService = sessionConfigApplicationService;
    }

    @Operation(summary = "查询面试会话配置")
    @GetMapping
    public ApiResponse<SessionConfigResponse> getConfig(
            @Parameter(description = "会话 ID") @PathVariable Long sessionId) {
        return ApiResponse.success(toResponse(sessionConfigApplicationService.getSessionConfig(sessionId)));
    }

    @Operation(summary = "创建或更新面试会话配置")
    @PutMapping
    public ApiResponse<SessionConfigResponse> upsertConfig(
            @Parameter(description = "会话 ID") @PathVariable Long sessionId,
            @Valid @RequestBody SessionConfigUpsertRequest request) {
        return ApiResponse.success(toResponse(sessionConfigApplicationService.upsertSessionConfig(sessionId, request)));
    }

    @Operation(summary = "删除面试会话配置")
    @DeleteMapping
    public ApiResponse<Map<String, Object>> deleteConfig(
            @Parameter(description = "会话 ID") @PathVariable Long sessionId) {
        sessionConfigApplicationService.deleteSessionConfig(sessionId);
        return ApiResponse.success(Map.of("deleted", true, "sessionId", sessionId));
    }

    private SessionConfigResponse toResponse(SessionConfigEntity entity) {
        SessionConfigResponse response = new SessionConfigResponse();
        response.setId(entity.getId());
        response.setSessionId(entity.getSessionId());
        response.setProviderCode(entity.getProviderCode());
        response.setModelName(entity.getModelName());
        response.setCustomSystemPrompt(entity.getCustomSystemPrompt());
        response.setCustomFollowUpPrompt(entity.getCustomFollowUpPrompt());
        response.setMaxFollowUpCount(entity.getMaxFollowUpCount());
        response.setTimeLimitMinutes(entity.getTimeLimitMinutes());
        response.setScoringDimensions(entity.getScoringDimensions());
        response.setEnableTts(entity.getEnableTts());
        response.setEnableAsr(entity.getEnableAsr());
        response.setTtsVoiceId(entity.getTtsVoiceId());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }
}
