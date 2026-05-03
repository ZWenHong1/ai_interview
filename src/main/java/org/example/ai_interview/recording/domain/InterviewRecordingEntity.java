package org.example.ai_interview.recording.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/*
 * 面试录制实体。
 *
 * CTO 视角：
 * 录制功能用于面试过程的音视频录制，支持回放和审计。
 * 存储使用对象存储（OSS/S3），数据库只保存元数据。
 */
@Data
@TableName("interview_recordings")
public class InterviewRecordingEntity {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long sessionId;
    private String recordingType;
    private String fileUrl;
    private Long fileSize;
    private Integer durationSeconds;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
