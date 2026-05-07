package org.example.ai_interview.question.interfaces.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class QuestionTagResponse {
    private Long id;
    private String tagCode;
    private String tagName;
    private String tagGroup;
    private LocalDateTime createdAt;
}
