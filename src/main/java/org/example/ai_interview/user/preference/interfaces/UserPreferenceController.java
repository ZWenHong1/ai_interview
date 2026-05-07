package org.example.ai_interview.user.preference.interfaces;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.user.preference.application.UserPreferenceApplicationService;
import org.example.ai_interview.user.preference.domain.UserPreferenceEntity;
import org.example.ai_interview.user.preference.interfaces.dto.UserPreferenceResponse;
import org.example.ai_interview.user.preference.interfaces.dto.UserPreferenceUpsertRequest;
import org.springframework.web.bind.annotation.*;

/*
 * 用户偏好 REST 接口。
 */
@Tag(name = "用户偏好管理", description = "候选人面试偏好配置")
@RestController
@RequestMapping("/api/v1/users/{userId}/preferences")
public class UserPreferenceController {

    private final UserPreferenceApplicationService userPreferenceApplicationService;

    public UserPreferenceController(UserPreferenceApplicationService userPreferenceApplicationService) {
        this.userPreferenceApplicationService = userPreferenceApplicationService;
    }

    @Operation(summary = "查询用户偏好")
    @GetMapping
    public ApiResponse<UserPreferenceResponse> getPreference(
            @Parameter(description = "用户 ID") @PathVariable Long userId) {
        return ApiResponse.success(toResponse(userPreferenceApplicationService.getPreference(userId)));
    }

    @Operation(summary = "创建或更新用户偏好")
    @PutMapping
    public ApiResponse<UserPreferenceResponse> upsertPreference(
            @Parameter(description = "用户 ID") @PathVariable Long userId,
            @RequestBody UserPreferenceUpsertRequest request) {
        UserPreferenceEntity entity = userPreferenceApplicationService.upsertPreference(
                userId,
                request.getDefaultTemplateId(),
                request.getDefaultVoiceCode(),
                request.getDefaultFollowUpStyle(),
                request.getDefaultSpeechRate()
        );
        return ApiResponse.success(toResponse(entity));
    }

    private UserPreferenceResponse toResponse(UserPreferenceEntity entity) {
        UserPreferenceResponse response = new UserPreferenceResponse();
        response.setId(entity.getId());
        response.setUserId(entity.getUserId());
        response.setDefaultTemplateId(entity.getDefaultTemplateId());
        response.setDefaultVoiceCode(entity.getDefaultVoiceCode());
        response.setDefaultFollowUpStyle(entity.getDefaultFollowUpStyle());
        response.setDefaultSpeechRate(entity.getDefaultSpeechRate());
        return response;
    }
}
