package org.example.ai_interview.notification.infrastructure;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/*
 * 仅日志记录的邮件网关（邮件未启用时的降级实现）。
 *
 * CTO 视角：
 * 当 SMTP 未配置时，邮件发送降级为日志记录，保证主链路不中断。
 */
@Component
@ConditionalOnProperty(name = "app.notification.mail-enabled", havingValue = "false", matchIfMissing = true)
public class LogOnlyEmailGateway implements EmailGateway {

    private static final Logger log = LoggerFactory.getLogger(LogOnlyEmailGateway.class);

    @Override
    public void sendEmail(String to, String subject, String body, boolean isHtml) {
        log.info("邮件未启用，仅记录日志 to={} subject={}", to, subject);
    }
}
