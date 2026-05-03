package org.example.ai_interview.ai.application;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ai_interview.ai.domain.LlmProviderConfigEntity;
import org.example.ai_interview.ai.infrastructure.mapper.LlmProviderConfigMapper;
import org.example.ai_interview.ai.interfaces.dto.LlmProviderConfigPageQuery;
import org.example.ai_interview.ai.interfaces.dto.LlmProviderConfigUpsertRequest;
import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.common.dto.AdminPageQuery;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.common.security.SecurityUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/*
 * Provider 配置后台应用服务。
 */
@Service
public class LlmProviderConfigAdminApplicationService {

    private final LlmProviderConfigMapper llmProviderConfigMapper;
    private final AuditLogApplicationService auditLogApplicationService;

    public LlmProviderConfigAdminApplicationService(LlmProviderConfigMapper llmProviderConfigMapper, AuditLogApplicationService auditLogApplicationService) {
        this.llmProviderConfigMapper = llmProviderConfigMapper;
        this.auditLogApplicationService = auditLogApplicationService;
    }

    public PageResponse<LlmProviderConfigEntity> listProviderConfigs(LlmProviderConfigPageQuery query) {
        LambdaQueryWrapper<LlmProviderConfigEntity> wrapper = new LambdaQueryWrapper<LlmProviderConfigEntity>()
                .orderByAsc(LlmProviderConfigEntity::getPriority)
                .orderByAsc(LlmProviderConfigEntity::getId);
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(item -> item.like(LlmProviderConfigEntity::getProviderCode, query.getKeyword())
                    .or().like(LlmProviderConfigEntity::getProviderName, query.getKeyword())
                    .or().like(LlmProviderConfigEntity::getDefaultModel, query.getKeyword()));
        }
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(LlmProviderConfigEntity::getEnabled, "ACTIVE".equalsIgnoreCase(query.getStatus()) ? 1 : 0);
        }
        if (StringUtils.hasText(query.getProviderCode())) {
            wrapper.eq(LlmProviderConfigEntity::getProviderCode, query.getProviderCode());
        }
        Page<LlmProviderConfigEntity> page = llmProviderConfigMapper.selectPage(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        PageResponse<LlmProviderConfigEntity> response = new PageResponse<>();
        response.setPage(page.getCurrent());
        response.setPageSize(page.getSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getRecords());
        return response;
    }

    public LlmProviderConfigEntity createProviderConfig(LlmProviderConfigUpsertRequest request) {
        if (llmProviderConfigMapper.selectOne(new LambdaQueryWrapper<LlmProviderConfigEntity>().eq(LlmProviderConfigEntity::getProviderCode, request.getProviderCode())) != null) {
            throw new BusinessException("PROVIDER_ALREADY_EXISTS", "Provider 编码已存在", HttpStatus.CONFLICT);
        }
        LlmProviderConfigEntity entity = new LlmProviderConfigEntity();
        entity.setProviderCode(request.getProviderCode());
        entity.setProviderName(request.getProviderName());
        entity.setBaseUrl(request.getBaseUrl());
        entity.setDefaultModel(request.getDefaultModel());
        entity.setEnabled(request.getEnabled());
        entity.setPriority(request.getPriority());
        entity.setConfigJson(request.getConfigJson());
        llmProviderConfigMapper.insert(entity);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "CREATE", "LLM_PROVIDER", String.valueOf(entity.getId()), "创建Provider:" + request.getProviderCode());
        return entity;
    }

    public LlmProviderConfigEntity updateProviderConfig(Long id, LlmProviderConfigUpsertRequest request) {
        LlmProviderConfigEntity entity = llmProviderConfigMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("PROVIDER_NOT_FOUND", "Provider 配置不存在", HttpStatus.NOT_FOUND);
        }
        entity.setProviderCode(request.getProviderCode());
        entity.setProviderName(request.getProviderName());
        entity.setBaseUrl(request.getBaseUrl());
        entity.setDefaultModel(request.getDefaultModel());
        entity.setEnabled(request.getEnabled());
        entity.setPriority(request.getPriority());
        entity.setConfigJson(request.getConfigJson());
        llmProviderConfigMapper.updateById(entity);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "UPDATE", "LLM_PROVIDER", String.valueOf(id), "更新Provider:" + request.getProviderCode());
        return entity;
    }

    public LlmProviderConfigEntity getProviderConfig(Long id) {
        LlmProviderConfigEntity entity = llmProviderConfigMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("PROVIDER_NOT_FOUND", "Provider 配置不存在", HttpStatus.NOT_FOUND);
        }
        return entity;
    }

    public void updateProviderConfigStatus(List<Long> ids, String status) {
        Integer enabled = "ACTIVE".equalsIgnoreCase(status) ? 1 : 0;
        for (Long id : ids) {
            LlmProviderConfigEntity entity = llmProviderConfigMapper.selectById(id);
            if (entity != null) {
                entity.setEnabled(enabled);
                llmProviderConfigMapper.updateById(entity);
            }
        }
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "BATCH_STATUS", "LLM_PROVIDER", ids.toString(), "批量更新 Provider 状态为:" + status);
    }

    public void deleteProviderConfig(Long id) {
        LlmProviderConfigEntity entity = llmProviderConfigMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("PROVIDER_NOT_FOUND", "Provider 配置不存在", HttpStatus.NOT_FOUND);
        }
        if ("openai".equalsIgnoreCase(entity.getProviderCode())) {
            throw new BusinessException("PROVIDER_PROTECTED", "默认 OpenAI Provider 受保护，不能删除", HttpStatus.CONFLICT);
        }
        llmProviderConfigMapper.deleteById(id);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "DELETE", "LLM_PROVIDER", String.valueOf(id), "删除Provider");
    }

    public void deleteProviderConfigs(List<Long> ids) {
        for (Long id : ids) {
            LlmProviderConfigEntity entity = llmProviderConfigMapper.selectById(id);
            if (entity != null && "openai".equalsIgnoreCase(entity.getProviderCode())) {
                throw new BusinessException("PROVIDER_PROTECTED", "默认 OpenAI Provider 受保护，不能批量删除", HttpStatus.CONFLICT);
            }
        }
        llmProviderConfigMapper.deleteByIds(ids);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "BATCH_DELETE", "LLM_PROVIDER", ids.toString(), "批量删除 Provider");
    }
}
