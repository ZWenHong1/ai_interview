package org.example.ai_interview.notification.interfaces.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/*
 * 发送邮件请求 DTO。
 */
@Data
public class SendEmailRequest {

    private Long userId;

    @NotBlank(message = "email 不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;

    @NotBlank(message = "subject 不能为空")
    private String subject;

    @NotBlank(message = "content 不能为空")
    private String content;

    private Boolean isHtml;
}
