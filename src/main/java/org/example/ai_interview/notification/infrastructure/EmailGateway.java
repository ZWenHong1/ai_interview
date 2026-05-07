package org.example.ai_interview.notification.infrastructure;

/*
 * 邮件发送网关接口。
 *
 * CTO 视角：
 * 抽象邮件发送能力，便于后续替换为 SendGrid、阿里云邮件等第三方服务。
 */
public interface EmailGateway {

    /*
     * 发送邮件。
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param body 邮件正文
     * @param isHtml 是否 HTML 格式
     */
    void sendEmail(String to, String subject, String body, boolean isHtml);
}
