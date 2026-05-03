package org.example.ai_interview.notification.interfaces;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.ai_interview.common.api.ApiResponse;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.notification.application.NotificationApplicationService;
import org.example.ai_interview.notification.domain.NotificationEntity;
import org.example.ai_interview.notification.interfaces.dto.NotificationResponse;
import org.example.ai_interview.notification.interfaces.dto.SendEmailRequest;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/*
 * 通知管理 REST 接口。
 *
 * CTO 视角：
 * 通知接口支持邮件发送和通知查询。
 */
@Tag(name = "通知管理", description = "邮件和站内信通知管理")
@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationApplicationService notificationApplicationService;

    public NotificationController(NotificationApplicationService notificationApplicationService) {
        this.notificationApplicationService = notificationApplicationService;
    }

    @Operation(summary = "发送邮件通知")
    @PostMapping("/email")
    public ApiResponse<NotificationResponse> sendEmail(@Valid @RequestBody SendEmailRequest request) {
        NotificationEntity notification = notificationApplicationService.sendEmail(
                request.getUserId(),
                request.getEmail(),
                request.getSubject(),
                request.getContent(),
                Boolean.TRUE.equals(request.getIsHtml())
        );
        return ApiResponse.success(toResponse(notification));
    }

    @Operation(summary = "查询用户通知列表")
    @GetMapping
    public ApiResponse<PageResponse<NotificationResponse>> listNotifications(
            @Parameter(description = "用户 ID") @RequestParam Long userId,
            @Parameter(description = "页码，默认 1") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小，默认 10") @RequestParam(defaultValue = "10") int pageSize
    ) {
        PageResponse<NotificationEntity> entityPage = notificationApplicationService.listNotifications(userId, page, pageSize);
        PageResponse<NotificationResponse> response = new PageResponse<>();
        response.setPage(entityPage.getPage());
        response.setPageSize(entityPage.getPageSize());
        response.setTotal(entityPage.getTotal());
        response.setItems(entityPage.getItems().stream().map(this::toResponse).toList());
        return ApiResponse.success(response);
    }

    @Operation(summary = "标记通知为已读")
    @PatchMapping("/{id}/read")
    public ApiResponse<Map<String, Object>> markAsRead(
            @Parameter(description = "通知 ID") @PathVariable Long id) {
        notificationApplicationService.markAsRead(id);
        return ApiResponse.success(Map.of("read", true, "id", id));
    }

    private NotificationResponse toResponse(NotificationEntity entity) {
        NotificationResponse response = new NotificationResponse();
        response.setId(entity.getId());
        response.setUserId(entity.getUserId());
        response.setChannel(entity.getChannel());
        response.setSubject(entity.getSubject());
        response.setContent(entity.getContent());
        response.setRecipientEmail(entity.getRecipientEmail());
        response.setStatus(entity.getStatus());
        response.setSentAt(entity.getSentAt());
        response.setCreatedAt(entity.getCreatedAt());
        return response;
    }
}
