package org.example.ai_interview.notification;

import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.notification.application.NotificationApplicationService;
import org.example.ai_interview.notification.domain.NotificationEntity;
import org.example.ai_interview.notification.infrastructure.mapper.NotificationMapper;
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
class NotificationApplicationServiceTest {

    @Mock
    private NotificationMapper notificationMapper;

    @Mock
    private EmailGateway emailGateway;

    @InjectMocks
    private NotificationApplicationService notificationApplicationService;

    private NotificationEntity testNotification;

    @BeforeEach
    void setUp() {
        testNotification = new NotificationEntity();
        testNotification.setId(1L);
        testNotification.setUserId(100L);
        testNotification.setChannel("EMAIL");
        testNotification.setSubject("面试邀请");
        testNotification.setContent("您已成功预约面试");
        testNotification.setRecipientEmail("test@example.com");
        testNotification.setStatus("SENT");
        testNotification.setSentAt(LocalDateTime.now());
        testNotification.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void sendEmail_Success() {
        when(notificationMapper.insert(any(NotificationEntity.class))).thenReturn(1);
        when(notificationMapper.updateById(any(NotificationEntity.class))).thenReturn(1);

        NotificationEntity result = notificationApplicationService.sendEmail(
                100L,
                "test@example.com",
                "面试邀请",
                "您已成功预约面试",
                false
        );

        assertNotNull(result);
        verify(emailGateway).sendEmail(any(), any(), any(), anyBoolean());
    }

    @Test
    void markAsRead_Success() {
        when(notificationMapper.selectById(eq(1L))).thenReturn(testNotification);
        when(notificationMapper.updateById(any(NotificationEntity.class))).thenReturn(1);

        assertDoesNotThrow(() -> notificationApplicationService.markAsRead(1L));
        verify(notificationMapper).updateById(any(NotificationEntity.class));
    }

    @Test
    void markAsRead_NotFound() {
        when(notificationMapper.selectById(eq(999L))).thenReturn(null);

        assertThrows(BusinessException.class, () -> notificationApplicationService.markAsRead(999L));
    }
}
