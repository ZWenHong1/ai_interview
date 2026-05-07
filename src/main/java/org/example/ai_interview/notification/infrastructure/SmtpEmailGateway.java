package org.example.ai_interview.notification.infrastructure;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

/*
 * SMTP 邮件发送实现。
 *
 * CTO 视角：
 * 使用 Spring Boot Mail Starter 的 JavaMailSender 发送邮件。
 * 通过 app.notification.mail-enabled 配置开关，未配置 SMTP 时自动降级为仅记录。
 */
@Component
@ConditionalOnProperty(name = "app.notification.mail-enabled", havingValue = "true", matchIfMissing = false)
public class SmtpEmailGateway implements EmailGateway {

    private static final Logger log = LoggerFactory.getLogger(SmtpEmailGateway.class);

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public SmtpEmailGateway(JavaMailSender mailSender, org.example.ai_interview.notification.infrastructure.NotificationMailProperties mailProperties) {
        this.mailSender = mailSender;
        this.fromAddress = mailProperties.getFromAddress();
    }

    @Override
    public void sendEmail(String to, String subject, String body, boolean isHtml) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, isHtml);
            mailSender.send(message);
            log.info("邮件发送成功 to={} subject={}", to, subject);
        } catch (MessagingException e) {
            log.error("邮件发送失败 to={} subject={} error={}", to, subject, e.getMessage(), e);
            throw new RuntimeException("邮件发送失败: " + e.getMessage(), e);
        }
    }
}
