package org.example.ai_interview.candidate.interfaces.dto;

import lombok.Data;

import java.time.LocalDateTime;

/*
 * 候选人响应 DTO。
 */
@Data
public class CandidateResponse {

    private Long id;
    private String externalId;
    private String displayName;
    private String email;
    private String phone;
    private String resumeUrl;
    private String status;
    private Long organizationId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
