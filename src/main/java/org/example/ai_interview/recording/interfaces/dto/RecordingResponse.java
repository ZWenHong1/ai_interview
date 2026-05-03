package org.example.ai_interview.recording.interfaces.dto;

import lombok.Data;

import java.time.LocalDateTime;

/*
 * 面试录制响应 DTO。
 */
@Data
public class RecordingResponse {

    private Long id;
    private Long sessionId;
    private String recordingType;
    private String fileUrl;
    private Long fileSize;
    private Integer durationSeconds;
    private String status;
    private LocalDateTime createdAt;
}
