package org.example.ai_interview.interview.config;
import org.example.ai_interview.interview.config.mapper.SessionConfigMapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ai_interview.interview.config.dto.SessionConfigUpsertRequest;
import org.example.ai_interview.common.error.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/*
 * 面试会话配置应用服务。
 *
 * CTO 视角：
 * 每个面试会话可以有独立的配置，支持不同岗位、不同级别的定制化面试。
 * 配置包括 AI 模型选择、自定义 Prompt、评分维度等。
 */
@Service
public class SessionConfigApplicationService {

    private final SessionConfigMapper sessionConfigMapper;

    public SessionConfigApplicationService(SessionConfigMapper sessionConfigMapper) {
        this.sessionConfigMapper = sessionConfigMapper;
    }

    /*
     * 查询面试会话配置。
     *
     * @param sessionId 会话 ID
     * @return 会话配置
     */
    public SessionConfigEntity getSessionConfig(Long sessionId) {
        LambdaQueryWrapper<SessionConfigEntity> wrapper = new LambdaQueryWrapper<SessionConfigEntity>()
                .eq(SessionConfigEntity::getSessionId, sessionId);
        SessionConfigEntity config = sessionConfigMapper.selectOne(wrapper);
        if (config == null) {
            throw new BusinessException("SESSION_CONFIG_NOT_FOUND", "会话配置不存在", HttpStatus.NOT_FOUND);
        }
        return config;
    }

    /*
     * 创建或更新面试会话配置。
     *
     * @param sessionId 会话 ID
     * @param request 配置请求
     * @return 会话配置
     */
    public SessionConfigEntity upsertSessionConfig(Long sessionId, SessionConfigUpsertRequest request) {
        LambdaQueryWrapper<SessionConfigEntity> wrapper = new LambdaQueryWrapper<SessionConfigEntity>()
                .eq(SessionConfigEntity::getSessionId, sessionId);
        SessionConfigEntity config = sessionConfigMapper.selectOne(wrapper);

        if (config == null) {
            config = new SessionConfigEntity();
            config.setSessionId(sessionId);
            config.setCreatedAt(LocalDateTime.now());
        }

        if (request.getProviderCode() != null) {
            config.setProviderCode(request.getProviderCode());
        }
        if (request.getModelName() != null) {
            config.setModelName(request.getModelName());
        }
        if (request.getCustomSystemPrompt() != null) {
            config.setCustomSystemPrompt(request.getCustomSystemPrompt());
        }
        if (request.getCustomFollowUpPrompt() != null) {
            config.setCustomFollowUpPrompt(request.getCustomFollowUpPrompt());
        }
        if (request.getMaxFollowUpCount() != null) {
            config.setMaxFollowUpCount(request.getMaxFollowUpCount());
        }
        if (request.getTimeLimitMinutes() != null) {
            config.setTimeLimitMinutes(request.getTimeLimitMinutes());
        }
        if (request.getScoringDimensions() != null) {
            config.setScoringDimensions(request.getScoringDimensions());
        }
        if (request.getEnableTts() != null) {
            config.setEnableTts(request.getEnableTts());
        }
        if (request.getEnableAsr() != null) {
            config.setEnableAsr(request.getEnableAsr());
        }
        if (request.getTtsVoiceId() != null) {
            config.setTtsVoiceId(request.getTtsVoiceId());
        }

        config.setUpdatedAt(LocalDateTime.now());

        if (config.getId() == null) {
            sessionConfigMapper.insert(config);
        } else {
            sessionConfigMapper.updateById(config);
        }

        return config;
    }

    /*
     * 删除面试会话配置。
     *
     * @param sessionId 会话 ID
     */
    public void deleteSessionConfig(Long sessionId) {
        LambdaQueryWrapper<SessionConfigEntity> wrapper = new LambdaQueryWrapper<SessionConfigEntity>()
                .eq(SessionConfigEntity::getSessionId, sessionId);
        sessionConfigMapper.delete(wrapper);
    }
}
