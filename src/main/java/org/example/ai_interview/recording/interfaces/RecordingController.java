package org.example.ai_interview.recording.interfaces;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.recording.application.RecordingApplicationService;
import org.example.ai_interview.recording.domain.InterviewRecordingEntity;
import org.example.ai_interview.recording.interfaces.dto.RecordingResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/*
 * 面试录制 REST 接口。
 *
 * CTO 视角：
 * 录制接口支持音视频上传和回放，用于面试过程的记录和审计。
 */
@Tag(name = "面试录制管理", description = "面试过程的音视频录制管理")
@RestController
@RequestMapping("/api/v1/interview-sessions/{sessionId}/recordings")
public class RecordingController {

    private final RecordingApplicationService recordingApplicationService;

    public RecordingController(RecordingApplicationService recordingApplicationService) {
        this.recordingApplicationService = recordingApplicationService;
    }

    @Operation(summary = "上传面试录制文件")
    @PostMapping
    public ApiResponse<RecordingResponse> uploadRecording(
            @Parameter(description = "会话 ID") @PathVariable Long sessionId,
            @Parameter(description = "录制类型：AUDIO/VIDEO") @RequestParam(defaultValue = "AUDIO") String recordingType,
            @Parameter(description = "录制文件") @RequestParam("file") MultipartFile file
    ) {
        return ApiResponse.success(toResponse(recordingApplicationService.uploadRecording(sessionId, recordingType, file)));
    }

    @Operation(summary = "查询会话的所有录制")
    @GetMapping
    public ApiResponse<List<RecordingResponse>> listRecordings(
            @Parameter(description = "会话 ID") @PathVariable Long sessionId) {
        return ApiResponse.success(recordingApplicationService.listRecordings(sessionId).stream()
                .map(this::toResponse)
                .toList());
    }

    @Operation(summary = "查询单个录制详情")
    @GetMapping("/{id}")
    public ApiResponse<RecordingResponse> getRecording(
            @Parameter(description = "会话 ID") @PathVariable Long sessionId,
            @Parameter(description = "录制 ID") @PathVariable Long id) {
        return ApiResponse.success(toResponse(recordingApplicationService.getRecording(id)));
    }

    @Operation(summary = "删除面试录制")
    @DeleteMapping("/{id}")
    public ApiResponse<Map<String, Object>> deleteRecording(
            @Parameter(description = "会话 ID") @PathVariable Long sessionId,
            @Parameter(description = "录制 ID") @PathVariable Long id) {
        recordingApplicationService.deleteRecording(id);
        return ApiResponse.success(Map.of("deleted", true, "id", id));
    }

    private RecordingResponse toResponse(InterviewRecordingEntity entity) {
        RecordingResponse response = new RecordingResponse();
        response.setId(entity.getId());
        response.setSessionId(entity.getSessionId());
        response.setRecordingType(entity.getRecordingType());
        response.setFileUrl(entity.getFileUrl());
        response.setFileSize(entity.getFileSize());
        response.setDurationSeconds(entity.getDurationSeconds());
        response.setStatus(entity.getStatus());
        response.setCreatedAt(entity.getCreatedAt());
        return response;
    }
}
