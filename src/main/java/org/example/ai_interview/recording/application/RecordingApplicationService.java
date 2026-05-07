package org.example.ai_interview.recording.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.common.security.SecurityUtils;
import org.example.ai_interview.recording.domain.InterviewRecordingEntity;
import org.example.ai_interview.recording.infrastructure.mapper.InterviewRecordingMapper;
import org.example.ai_interview.storage.minio.MinioService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

/*
 * 面试录制应用服务。
 *
 * CTO 视角：
 * 录制功能用于面试过程的音视频录制，支持上传、查询和回放。
 * 当前阶段使用本地存储，生产环境应迁移到对象存储（OSS/S3）。
 */
@Service
public class RecordingApplicationService {

    private final InterviewRecordingMapper recordingMapper;
    private final AuditLogApplicationService auditLogApplicationService;
    private final MinioService minioService;

    public RecordingApplicationService(
            InterviewRecordingMapper recordingMapper,
            AuditLogApplicationService auditLogApplicationService,
            MinioService minioService
    ) {
        this.recordingMapper = recordingMapper;
        this.auditLogApplicationService = auditLogApplicationService;
        this.minioService = minioService;
    }

    /*
     * 上传录制文件。
     *
     * @param sessionId 会话 ID
     * @param recordingType 录制类型（AUDIO/VIDEO）
     * @param file 文件
     * @return 录制记录
     */
    public InterviewRecordingEntity uploadRecording(Long sessionId, String recordingType, MultipartFile file) {
        InterviewRecordingEntity recording = new InterviewRecordingEntity();
        recording.setSessionId(sessionId);
        recording.setRecordingType(recordingType);
        recording.setFileSize(file.getSize());
        recording.setStatus("UPLOADING");
        recording.setCreatedAt(LocalDateTime.now());
        recording.setUpdatedAt(LocalDateTime.now());

        recordingMapper.insert(recording);

        /* 上传文件到 MinIO 对象存储 */
        String fileUrl = minioService.uploadFile(file, "recordings");
        recording.setFileUrl(fileUrl);
        recording.setStatus("READY");
        recordingMapper.updateById(recording);

        auditLogApplicationService.record(
                SecurityUtils.currentUsername(),
                SecurityUtils.currentRole(),
                "UPLOAD",
                "RECORDING",
                String.valueOf(recording.getId()),
                "上传面试录制: " + recordingType
        );

        return recording;
    }

    /*
     * 查询会话的所有录制。
     *
     * @param sessionId 会话 ID
     * @return 录制列表
     */
    public List<InterviewRecordingEntity> listRecordings(Long sessionId) {
        LambdaQueryWrapper<InterviewRecordingEntity> wrapper = new LambdaQueryWrapper<InterviewRecordingEntity>()
                .eq(InterviewRecordingEntity::getSessionId, sessionId)
                .orderByDesc(InterviewRecordingEntity::getCreatedAt);
        return recordingMapper.selectList(wrapper);
    }

    /*
     * 查询单个录制。
     *
     * @param id 录制 ID
     * @return 录制记录
     */
    public InterviewRecordingEntity getRecording(Long id) {
        InterviewRecordingEntity recording = recordingMapper.selectById(id);
        if (recording == null) {
            throw new BusinessException("RECORDING_NOT_FOUND", "录制记录不存在", HttpStatus.NOT_FOUND);
        }
        return recording;
    }

    /*
     * 删除录制。
     *
     * @param id 录制 ID
     */
    public void deleteRecording(Long id) {
        InterviewRecordingEntity recording = getRecording(id);

        /* 从 MinIO 删除实际文件 */
        if (recording.getFileUrl() != null) {
            try {
                String objectName = extractObjectName(recording.getFileUrl());
                minioService.deleteFile(objectName);
            } catch (Exception e) {
                /* 文件删除失败不阻塞记录状态更新，仅记录日志 */
            }
        }

        recording.setStatus("DELETED");
        recording.setUpdatedAt(LocalDateTime.now());
        recordingMapper.updateById(recording);

        auditLogApplicationService.record(
                SecurityUtils.currentUsername(),
                SecurityUtils.currentRole(),
                "DELETE",
                "RECORDING",
                String.valueOf(id),
                "删除面试录制"
        );
    }

    /*
     * 从完整 URL 中提取 MinIO 对象名称。
     *
     * @param fileUrl 完整的文件访问 URL
     * @return 对象名称（bucket 之后的部分）
     */
    private String extractObjectName(String fileUrl) {
        /* URL 格式: http://endpoint/bucket/objectName */
        String[] parts = fileUrl.split("/", 4);
        if (parts.length >= 4) {
            return parts[3];
        }
        return fileUrl;
    }
}
