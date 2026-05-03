package org.example.ai_interview.notification.interfaces.dto;

import lombok.Data;

import java.time.LocalDateTime;

/*
 * 通知响应 DTO。
 */
@Data
public class NotificationResponse {

    private Long id;
    private Long userId;
    private String channel;
    private String subject;
    private String content;
    private String recipientEmail;
    private String status;
    private LocalDateTime sentAt;
    private LocalDateTime createdAt;
}
