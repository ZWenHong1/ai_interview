package org.example.ai_interview.notification;

import org.example.ai_interview.common.error.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import jakarta.mail.internet.MimeMessage;

/*
 * SMTP 邮件网关实现。
 *
 * CTO 视角：
 * 当前使用 Spring Mail SMTP，生产环境可替换为 SendGrid、阿里云邮件等。
 */
@Component
public class SmtpEmailGateway implements EmailGateway {

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public SmtpEmailGateway(
            JavaMailSender mailSender,
            @Value("${app.mail.from-address:noreply@ai-interview.com}") String fromAddress
    ) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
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
        } catch (Exception e) {
            throw new BusinessException("EMAIL_SEND_FAILED", "邮件发送失败: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
