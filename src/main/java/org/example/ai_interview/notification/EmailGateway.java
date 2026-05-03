package org.example.ai_interview.notification;

/*
 * 邮件发送网关接口。
 *
 * CTO 视角：
 * 邮件网关支持多种邮件服务（SMTP、SendGrid、阿里云邮件等）。
 */
public interface EmailGateway {

    /*
     * 发送邮件。
     *
     * @param to 收件人
     * @param subject 主题
     * @param body 内容
     * @param isHtml 是否 HTML 格式
     */
    void sendEmail(String to, String subject, String body, boolean isHtml);
}
