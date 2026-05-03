package org.example.ai_interview.candidate.interfaces.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/*
 * 候选人创建/更新请求 DTO。
 */
@Data
public class CandidateUpsertRequest {

    @NotBlank(message = "externalId 不能为空")
    private String externalId;

    @NotBlank(message = "displayName 不能为空")
    private String displayName;

    @Email(message = "邮箱格式不正确")
    private String email;

    private String phone;

    private String resumeUrl;

    private Long organizationId;
}
