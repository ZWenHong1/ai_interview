package org.example.ai_interview.user.preference.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ai_interview.user.preference.domain.UserPreferenceEntity;
import org.example.ai_interview.user.preference.infrastructure.mapper.UserPreferenceMapper;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserPreferenceApplicationServiceTest {

    @Test
    void getPreference_shouldReturnDefaultWhenNotFound() {
        UserPreferenceMapper mapper = mock(UserPreferenceMapper.class);
        when(mapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(mapper.insert(any(UserPreferenceEntity.class))).thenAnswer(invocation -> {
            UserPreferenceEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return 1;
        });

        UserPreferenceApplicationService service = new UserPreferenceApplicationService(mapper);
        UserPreferenceEntity result = service.getPreference(100L);

        assertNotNull(result);
        assertEquals(100L, result.getUserId());
        assertEquals("BALANCED", result.getDefaultFollowUpStyle());
        assertEquals(BigDecimal.ONE, result.getDefaultSpeechRate());
        verify(mapper).insert(any(UserPreferenceEntity.class));
    }

    @Test
    void getPreference_shouldReturnExistingWhenFound() {
        UserPreferenceMapper mapper = mock(UserPreferenceMapper.class);
        UserPreferenceEntity existing = new UserPreferenceEntity();
        existing.setId(1L);
        existing.setUserId(100L);
        existing.setDefaultFollowUpStyle("STRICT");
        when(mapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existing);

        UserPreferenceApplicationService service = new UserPreferenceApplicationService(mapper);
        UserPreferenceEntity result = service.getPreference(100L);

        assertEquals(1L, result.getId());
        assertEquals("STRICT", result.getDefaultFollowUpStyle());
        verify(mapper, never()).insert(any(UserPreferenceEntity.class));
    }

    @Test
    void upsertPreference_shouldCreateWhenNotFound() {
        UserPreferenceMapper mapper = mock(UserPreferenceMapper.class);
        when(mapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(mapper.insert(any(UserPreferenceEntity.class))).thenAnswer(invocation -> {
            UserPreferenceEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return 1;
        });

        UserPreferenceApplicationService service = new UserPreferenceApplicationService(mapper);
        UserPreferenceEntity result = service.upsertPreference(100L, 200L, "zh-CN-female-001", "STRICT", new BigDecimal("1.2"));

        assertEquals(200L, result.getDefaultTemplateId());
        assertEquals("zh-CN-female-001", result.getDefaultVoiceCode());
        assertEquals("STRICT", result.getDefaultFollowUpStyle());
        assertEquals(new BigDecimal("1.2"), result.getDefaultSpeechRate());
        verify(mapper).insert(any(UserPreferenceEntity.class));
    }

    @Test
    void upsertPreference_shouldUpdateWhenFound() {
        UserPreferenceMapper mapper = mock(UserPreferenceMapper.class);
        UserPreferenceEntity existing = new UserPreferenceEntity();
        existing.setId(1L);
        existing.setUserId(100L);
        existing.setDefaultFollowUpStyle("BALANCED");
        when(mapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existing);
        when(mapper.updateById(any(UserPreferenceEntity.class))).thenReturn(1);

        UserPreferenceApplicationService service = new UserPreferenceApplicationService(mapper);
        UserPreferenceEntity result = service.upsertPreference(100L, null, null, "GENTLE", null);

        assertEquals("GENTLE", result.getDefaultFollowUpStyle());
        verify(mapper).updateById(any(UserPreferenceEntity.class));
        verify(mapper, never()).insert(any(UserPreferenceEntity.class));
    }
}
