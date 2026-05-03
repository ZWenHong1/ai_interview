package org.example.ai_interview.ai.application;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ai_interview.ai.domain.PromptConfigEntity;
import org.example.ai_interview.ai.infrastructure.mapper.PromptConfigMapper;
import org.example.ai_interview.ai.interfaces.dto.PromptConfigPageQuery;
import org.example.ai_interview.ai.interfaces.dto.PromptConfigUpsertRequest;
import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.common.dto.AdminPageQuery;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.security.SecurityUtils;
import org.example.ai_interview.question.domain.InterviewTemplateEntity;
import org.example.ai_interview.question.infrastructure.mapper.InterviewTemplateMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/*
 * Prompt 配置后台应用服务。
 */
@Service
public class PromptConfigApplicationService {

    private final PromptConfigMapper promptConfigMapper;
    private final InterviewTemplateMapper interviewTemplateMapper;
    private final AuditLogApplicationService auditLogApplicationService;

    public PromptConfigApplicationService(
            PromptConfigMapper promptConfigMapper,
            InterviewTemplateMapper interviewTemplateMapper,
            AuditLogApplicationService auditLogApplicationService
    ) {
        this.promptConfigMapper = promptConfigMapper;
        this.interviewTemplateMapper = interviewTemplateMapper;
        this.auditLogApplicationService = auditLogApplicationService;
    }

    public PageResponse<PromptConfigEntity> listPromptConfigs(PromptConfigPageQuery query) {
        LambdaQueryWrapper<PromptConfigEntity> wrapper = new LambdaQueryWrapper<PromptConfigEntity>()
                .orderByDesc(PromptConfigEntity::getId);
        Long tenantId = SecurityUtils.currentTenantId();
        if (tenantId != null) {
            wrapper.eq(PromptConfigEntity::getTenantId, tenantId);
        }
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(item -> item.like(PromptConfigEntity::getPromptCode, query.getKeyword())
                    .or().like(PromptConfigEntity::getPromptName, query.getKeyword())
                    .or().like(PromptConfigEntity::getPromptType, query.getKeyword()));
        }
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(PromptConfigEntity::getStatus, query.getStatus());
        }
        if (StringUtils.hasText(query.getPromptType())) {
            wrapper.eq(PromptConfigEntity::getPromptType, query.getPromptType());
        }
        Page<PromptConfigEntity> page = promptConfigMapper.selectPage(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        PageResponse<PromptConfigEntity> response = new PageResponse<>();
        response.setPage(page.getCurrent());
        response.setPageSize(page.getSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getRecords());
        return response;
    }

    public PromptConfigEntity createPromptConfig(PromptConfigUpsertRequest request) {
        if (promptConfigMapper.selectOne(new LambdaQueryWrapper<PromptConfigEntity>().eq(PromptConfigEntity::getPromptCode, request.getPromptCode())) != null) {
            throw new org.example.ai_interview.common.error.BusinessException("PROMPT_ALREADY_EXISTS", "Prompt 编码已存在", HttpStatus.CONFLICT);
        }
        PromptConfigEntity entity = new PromptConfigEntity();
        entity.setPromptCode(request.getPromptCode());
        entity.setPromptName(request.getPromptName());
        entity.setTenantId(SecurityUtils.currentTenantId());
        entity.setPromptType(request.getPromptType());
        entity.setContent(request.getContent());
        entity.setStatus(request.getStatus());
        promptConfigMapper.insert(entity);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "CREATE", "PROMPT_CONFIG", String.valueOf(entity.getId()), "创建Prompt:" + request.getPromptCode());
        return entity;
    }

    public PromptConfigEntity updatePromptConfig(Long id, PromptConfigUpsertRequest request) {
        PromptConfigEntity entity = promptConfigMapper.selectById(id);
        if (entity == null) {
            throw new org.example.ai_interview.common.error.BusinessException("PROMPT_NOT_FOUND", "Prompt 配置不存在", HttpStatus.NOT_FOUND);
        }
        verifyTenantAccess(entity.getTenantId());
        entity.setPromptCode(request.getPromptCode());
        entity.setPromptName(request.getPromptName());
        entity.setPromptType(request.getPromptType());
        entity.setContent(request.getContent());
        entity.setStatus(request.getStatus());
        promptConfigMapper.updateById(entity);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "UPDATE", "PROMPT_CONFIG", String.valueOf(id), "更新Prompt:" + request.getPromptCode());
        return entity;
    }

    public PromptConfigEntity getPromptConfig(Long id) {
        PromptConfigEntity entity = promptConfigMapper.selectById(id);
        if (entity == null) {
            throw new org.example.ai_interview.common.error.BusinessException("PROMPT_NOT_FOUND", "Prompt 配置不存在", HttpStatus.NOT_FOUND);
        }
        verifyTenantAccess(entity.getTenantId());
        return entity;
    }

    public void updatePromptConfigStatus(List<Long> ids, String status) {
        for (Long id : ids) {
            PromptConfigEntity entity = promptConfigMapper.selectById(id);
            if (entity != null) {
                verifyTenantAccess(entity.getTenantId());
                entity.setStatus(status);
                promptConfigMapper.updateById(entity);
            }
        }
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "BATCH_STATUS", "PROMPT_CONFIG", ids.toString(), "批量更新 Prompt 状态为:" + status);
    }

    public void deletePromptConfig(Long id) {
        PromptConfigEntity entity = promptConfigMapper.selectById(id);
        if (entity == null) {
            throw new org.example.ai_interview.common.error.BusinessException("PROMPT_NOT_FOUND", "Prompt 配置不存在", HttpStatus.NOT_FOUND);
        }
        verifyTenantAccess(entity.getTenantId());
        if (interviewTemplateMapper.selectCount(new LambdaQueryWrapper<InterviewTemplateEntity>().eq(InterviewTemplateEntity::getPromptProfile, entity.getPromptCode())) > 0) {
            throw new org.example.ai_interview.common.error.BusinessException("PROMPT_IN_USE", "Prompt 已被模板引用，不能删除", HttpStatus.CONFLICT);
        }
        promptConfigMapper.deleteById(id);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "DELETE", "PROMPT_CONFIG", String.valueOf(id), "删除Prompt");
    }

    public void deletePromptConfigs(List<Long> ids) {
        for (Long id : ids) {
            PromptConfigEntity entity = promptConfigMapper.selectById(id);
            if (entity != null) {
                verifyTenantAccess(entity.getTenantId());
            }
            if (entity != null && interviewTemplateMapper.selectCount(new LambdaQueryWrapper<InterviewTemplateEntity>().eq(InterviewTemplateEntity::getPromptProfile, entity.getPromptCode())) > 0) {
                throw new org.example.ai_interview.common.error.BusinessException("PROMPT_IN_USE", "存在被模板引用的 Prompt，不能批量删除", HttpStatus.CONFLICT);
            }
        }
        promptConfigMapper.deleteByIds(ids);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "BATCH_DELETE", "PROMPT_CONFIG", ids.toString(), "批量删除 Prompt");
    }

    private void verifyTenantAccess(Long entityTenantId) {
        Long currentTenantId = SecurityUtils.currentTenantId();
        if (currentTenantId != null && entityTenantId != null && !currentTenantId.equals(entityTenantId)) {
            throw new org.example.ai_interview.common.error.BusinessException("TENANT_ACCESS_DENIED", "不能访问其他租户的数据", HttpStatus.FORBIDDEN);
        }
    }
}
