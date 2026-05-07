package org.example.ai_interview.notification.infrastructure;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/*
 * 通知邮件配置属性。
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.notification")
public class NotificationMailProperties {

    /* 是否启用邮件发送；false 时仅记录通知，不实际发送 */
    private boolean mailEnabled = false;

    /* 发件人地址 */
    private String fromAddress = "noreply@ai-interview.com";
}
