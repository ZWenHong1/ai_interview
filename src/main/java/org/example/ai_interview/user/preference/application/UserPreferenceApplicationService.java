package org.example.ai_interview.user.preference.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ai_interview.user.preference.domain.UserPreferenceEntity;
import org.example.ai_interview.user.preference.infrastructure.mapper.UserPreferenceMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/*
 * 用户偏好应用服务。
 *
 * CTO 视角：
 * 一人一份偏好配置，支持 upsert 语义（存在则更新，不存在则创建）。
 */
@Service
public class UserPreferenceApplicationService {

    private final UserPreferenceMapper userPreferenceMapper;

    public UserPreferenceApplicationService(UserPreferenceMapper userPreferenceMapper) {
        this.userPreferenceMapper = userPreferenceMapper;
    }

    /*
     * 查询用户偏好。
     *
     * @param userId 用户 ID
     * @return 用户偏好，不存在时返回默认值
     */
    public UserPreferenceEntity getPreference(Long userId) {
        LambdaQueryWrapper<UserPreferenceEntity> wrapper = new LambdaQueryWrapper<UserPreferenceEntity>()
                .eq(UserPreferenceEntity::getUserId, userId);
        UserPreferenceEntity entity = userPreferenceMapper.selectOne(wrapper);
        if (entity == null) {
            entity = createDefaultPreference(userId);
        }
        return entity;
    }

    /*
     * 创建或更新用户偏好（upsert）。
     *
     * @param userId 用户 ID
     * @param templateId 默认模板 ID
     * @param voiceCode 默认音色编码
     * @param followUpStyle 默认追问风格
     * @param speechRate 默认语速
     * @return 更新后的偏好
     */
    public UserPreferenceEntity upsertPreference(
            Long userId,
            Long templateId,
            String voiceCode,
            String followUpStyle,
            BigDecimal speechRate
    ) {
        LambdaQueryWrapper<UserPreferenceEntity> wrapper = new LambdaQueryWrapper<UserPreferenceEntity>()
                .eq(UserPreferenceEntity::getUserId, userId);
        UserPreferenceEntity entity = userPreferenceMapper.selectOne(wrapper);

        if (entity == null) {
            entity = new UserPreferenceEntity();
            entity.setUserId(userId);
            entity.setDefaultFollowUpStyle("BALANCED");
            entity.setDefaultSpeechRate(BigDecimal.ONE);
            entity.setCreatedAt(LocalDateTime.now());
        }

        if (templateId != null) {
            entity.setDefaultTemplateId(templateId);
        }
        if (voiceCode != null) {
            entity.setDefaultVoiceCode(voiceCode);
        }
        if (followUpStyle != null) {
            entity.setDefaultFollowUpStyle(followUpStyle);
        }
        if (speechRate != null) {
            entity.setDefaultSpeechRate(speechRate);
        }
        entity.setUpdatedAt(LocalDateTime.now());

        if (entity.getId() == null) {
            userPreferenceMapper.insert(entity);
        } else {
            userPreferenceMapper.updateById(entity);
        }
        return entity;
    }

    private UserPreferenceEntity createDefaultPreference(Long userId) {
        UserPreferenceEntity entity = new UserPreferenceEntity();
        entity.setUserId(userId);
        entity.setDefaultFollowUpStyle("BALANCED");
        entity.setDefaultSpeechRate(BigDecimal.ONE);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        userPreferenceMapper.insert(entity);
        return entity;
    }
}
