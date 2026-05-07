package org.example.ai_interview.recording;

import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.recording.application.RecordingApplicationService;
import org.example.ai_interview.recording.domain.InterviewRecordingEntity;
import org.example.ai_interview.recording.infrastructure.mapper.InterviewRecordingMapper;
import org.example.ai_interview.storage.minio.MinioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecordingApplicationServiceTest {

    @Mock
    private InterviewRecordingMapper recordingMapper;

    @Mock
    private AuditLogApplicationService auditLogApplicationService;

    @Mock
    private MinioService minioService;

    @InjectMocks
    private RecordingApplicationService recordingApplicationService;

    private InterviewRecordingEntity testRecording;

    @BeforeEach
    void setUp() {
        testRecording = new InterviewRecordingEntity();
        testRecording.setId(1L);
        testRecording.setSessionId(100L);
        testRecording.setRecordingType("AUDIO");
        testRecording.setFileUrl("/recordings/1/audio.wav");
        testRecording.setFileSize(1024000L);
        testRecording.setStatus("READY");
        testRecording.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void listRecordings_Success() {
        when(recordingMapper.selectList(any())).thenReturn(List.of(testRecording));

        List<InterviewRecordingEntity> result = recordingApplicationService.listRecordings(100L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("AUDIO", result.get(0).getRecordingType());
    }

    @Test
    void getRecording_Success() {
        when(recordingMapper.selectById(eq(1L))).thenReturn(testRecording);

        InterviewRecordingEntity result = recordingApplicationService.getRecording(1L);

        assertNotNull(result);
        assertEquals("AUDIO", result.getRecordingType());
    }

    @Test
    void getRecording_NotFound() {
        when(recordingMapper.selectById(eq(999L))).thenReturn(null);

        assertThrows(BusinessException.class, () -> recordingApplicationService.getRecording(999L));
    }

    @Test
    void uploadRecording_Success() {
        when(recordingMapper.insert(any(InterviewRecordingEntity.class))).thenReturn(1);
        when(recordingMapper.updateById(any(InterviewRecordingEntity.class))).thenReturn(1);
        when(minioService.uploadFile(any(), any(String.class))).thenReturn("http://localhost:9000/ai-interview/recordings/test.wav");

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "audio.wav",
                "audio/wav",
                "test audio data".getBytes()
        );

        InterviewRecordingEntity result = recordingApplicationService.uploadRecording(100L, "AUDIO", file);

        assertNotNull(result);
        assertEquals("READY", result.getStatus());
    }

    @Test
    void deleteRecording_Success() {
        when(recordingMapper.selectById(eq(1L))).thenReturn(testRecording);
        when(recordingMapper.updateById(any(InterviewRecordingEntity.class))).thenReturn(1);

        assertDoesNotThrow(() -> recordingApplicationService.deleteRecording(1L));
        verify(recordingMapper).updateById(any(InterviewRecordingEntity.class));
    }
}
