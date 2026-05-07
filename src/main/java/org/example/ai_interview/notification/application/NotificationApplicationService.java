package org.example.ai_interview.notification.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.notification.domain.NotificationEntity;
import org.example.ai_interview.notification.infrastructure.EmailGateway;
import org.example.ai_interview.notification.infrastructure.mapper.NotificationMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/*
 * 通知应用服务。
 *
 * CTO 视角：
 * 通知系统支持多种渠道（邮件、站内信、短信）。
 * 当前仅实现通知记录管理，邮件发送功能后续集成。
 */
@Service
public class NotificationApplicationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationApplicationService.class);

    private final NotificationMapper notificationMapper;
    private final EmailGateway emailGateway;

    public NotificationApplicationService(NotificationMapper notificationMapper, EmailGateway emailGateway) {
        this.notificationMapper = notificationMapper;
        this.emailGateway = emailGateway;
    }

    /*
     * 发送邮件通知。
     *
     * 说明：
     * 通过 EmailGateway 实际发送邮件，发送成功状态为 SENT，失败为 FAILED。
     * 未启用邮件时降级为仅日志记录（LogOnlyEmailGateway）。
     *
     * @param userId 用户 ID
     * @param email 收件人邮箱
     * @param subject 主题
     * @param content 内容
     * @param isHtml 是否 HTML 格式
     * @return 通知记录
     */
    public NotificationEntity sendEmail(Long userId, String email, String subject, String content, boolean isHtml) {
        NotificationEntity notification = new NotificationEntity();
        notification.setUserId(userId);
        notification.setChannel("EMAIL");
        notification.setSubject(subject);
        notification.setContent(content);
        notification.setRecipientEmail(email);
        notification.setStatus("PENDING");
        notification.setCreatedAt(LocalDateTime.now());

        notificationMapper.insert(notification);

        /* 通过邮件网关发送 */
        try {
            emailGateway.sendEmail(email, subject, content, isHtml);
            notification.setStatus("SENT");
            notification.setSentAt(LocalDateTime.now());
        } catch (Exception e) {
            notification.setStatus("FAILED");
            notification.setErrorMessage(e.getMessage());
            log.error("邮件发送失败 userId={} email={} error={}", userId, email, e.getMessage(), e);
        }
        notificationMapper.updateById(notification);
        return notification;
    }

    /*
     * 查询用户通知列表。
     *
     * @param userId 用户 ID
     * @param page 页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    public PageResponse<NotificationEntity> listNotifications(Long userId, int page, int pageSize) {
        Page<NotificationEntity> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<NotificationEntity> wrapper = new LambdaQueryWrapper<NotificationEntity>()
                .eq(NotificationEntity::getUserId, userId)
                .orderByDesc(NotificationEntity::getCreatedAt);

        Page<NotificationEntity> result = notificationMapper.selectPage(pageParam, wrapper);

        PageResponse<NotificationEntity> response = new PageResponse<>();
        response.setPage(result.getCurrent());
        response.setPageSize(result.getSize());
        response.setTotal(result.getTotal());
        response.setItems(result.getRecords());
        return response;
    }

    /*
     * 标记通知为已读。
     *
     * @param id 通知 ID
     */
    public void markAsRead(Long id) {
        NotificationEntity notification = notificationMapper.selectById(id);
        if (notification == null) {
            throw new BusinessException("NOTIFICATION_NOT_FOUND", "通知不存在", HttpStatus.NOT_FOUND);
        }
        notification.setStatus("READ");
        notificationMapper.updateById(notification);
    }
}
