package org.example.ai_interview.notification.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * 通知实体。
 *
 * CTO 视角：
 * 通知系统支持邮件、站内信、短信等多种渠道。
 * 通知记录用于审计和追踪。
 */
@Data
@TableName("notifications")
public class NotificationEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String channel;
    private String templateCode;
    private String subject;
    private String content;
    private String recipientEmail;
    private String recipientPhone;
    private String status;
    private String errorMessage;
    private LocalDateTime sentAt;
    private LocalDateTime createdAt;
}
