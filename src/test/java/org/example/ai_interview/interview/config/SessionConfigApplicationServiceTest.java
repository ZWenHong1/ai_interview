package org.example.ai_interview.interview.config;

import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.interview.config.mapper.SessionConfigMapper;
import org.example.ai_interview.interview.config.dto.SessionConfigUpsertRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionConfigApplicationServiceTest {

    @Mock
    private SessionConfigMapper sessionConfigMapper;

    @InjectMocks
    private SessionConfigApplicationService sessionConfigApplicationService;

    private SessionConfigEntity testConfig;

    @BeforeEach
    void setUp() {
        testConfig = new SessionConfigEntity();
        testConfig.setId(1L);
        testConfig.setSessionId(100L);
        testConfig.setProviderCode("openai");
        testConfig.setModelName("gpt-4");
        testConfig.setMaxFollowUpCount(10);
        testConfig.setTimeLimitMinutes(30);
        testConfig.setEnableTts(false);
        testConfig.setEnableAsr(false);
        testConfig.setCreatedAt(LocalDateTime.now());
        testConfig.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void getSessionConfig_Success() {
        when(sessionConfigMapper.selectOne(any())).thenReturn(testConfig);

        SessionConfigEntity result = sessionConfigApplicationService.getSessionConfig(100L);

        assertNotNull(result);
        assertEquals("openai", result.getProviderCode());
        assertEquals("gpt-4", result.getModelName());
    }

    @Test
    void getSessionConfig_NotFound() {
        when(sessionConfigMapper.selectOne(any())).thenReturn(null);

        assertThrows(BusinessException.class, () -> sessionConfigApplicationService.getSessionConfig(999L));
    }

    @Test
    void upsertSessionConfig_CreateNew() {
        when(sessionConfigMapper.selectOne(any())).thenReturn(null);
        when(sessionConfigMapper.insert(any(SessionConfigEntity.class))).thenReturn(1);

        SessionConfigUpsertRequest request = new SessionConfigUpsertRequest();
        request.setProviderCode("deepseek");
        request.setModelName("deepseek-chat");
        request.setEnableTts(true);

        SessionConfigEntity result = sessionConfigApplicationService.upsertSessionConfig(200L, request);

        assertNotNull(result);
        assertEquals("deepseek", result.getProviderCode());
        assertTrue(result.getEnableTts());
    }

    @Test
    void upsertSessionConfig_UpdateExisting() {
        when(sessionConfigMapper.selectOne(any())).thenReturn(testConfig);
        when(sessionConfigMapper.updateById(any(SessionConfigEntity.class))).thenReturn(1);

        SessionConfigUpsertRequest request = new SessionConfigUpsertRequest();
        request.setModelName("gpt-4-turbo");

        SessionConfigEntity result = sessionConfigApplicationService.upsertSessionConfig(100L, request);

        assertNotNull(result);
        assertEquals("gpt-4-turbo", result.getModelName());
    }

    @Test
    void deleteSessionConfig_Success() {
        when(sessionConfigMapper.delete(any())).thenReturn(1);

        assertDoesNotThrow(() -> sessionConfigApplicationService.deleteSessionConfig(100L));
        verify(sessionConfigMapper).delete(any());
    }
}
