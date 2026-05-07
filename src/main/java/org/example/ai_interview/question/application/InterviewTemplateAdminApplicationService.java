package org.example.ai_interview.question.application;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.common.dto.AdminPageQuery;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.security.SecurityUtils;
import org.example.ai_interview.interview.infrastructure.InterviewSessionRepository;
import org.example.ai_interview.question.domain.InterviewTemplateEntity;
import org.example.ai_interview.question.infrastructure.mapper.InterviewTemplateMapper;
import org.example.ai_interview.question.interfaces.dto.InterviewTemplatePageQuery;
import org.example.ai_interview.question.interfaces.dto.InterviewTemplateUpsertRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/*
 * 模板后台应用服务。
 */
@Service
public class InterviewTemplateAdminApplicationService {

    private final InterviewTemplateMapper interviewTemplateMapper;
    private final InterviewSessionRepository interviewSessionRepository;
    private final AuditLogApplicationService auditLogApplicationService;

    public InterviewTemplateAdminApplicationService(
            InterviewTemplateMapper interviewTemplateMapper,
            InterviewSessionRepository interviewSessionRepository,
            AuditLogApplicationService auditLogApplicationService
    ) {
        this.interviewTemplateMapper = interviewTemplateMapper;
        this.interviewSessionRepository = interviewSessionRepository;
        this.auditLogApplicationService = auditLogApplicationService;
    }

    public PageResponse<InterviewTemplateEntity> listTemplates(InterviewTemplatePageQuery query) {
        LambdaQueryWrapper<InterviewTemplateEntity> wrapper = new LambdaQueryWrapper<InterviewTemplateEntity>()
                .orderByDesc(InterviewTemplateEntity::getId);
        Long tenantId = SecurityUtils.currentTenantId();
        if (tenantId != null) {
            wrapper.eq(InterviewTemplateEntity::getTenantId, tenantId);
        }
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(item -> item.like(InterviewTemplateEntity::getTemplateCode, query.getKeyword())
                    .or().like(InterviewTemplateEntity::getTemplateName, query.getKeyword())
                    .or().like(InterviewTemplateEntity::getJobRole, query.getKeyword()));
        }
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(InterviewTemplateEntity::getStatus, query.getStatus());
        }
        if (StringUtils.hasText(query.getJobRole())) {
            wrapper.eq(InterviewTemplateEntity::getJobRole, query.getJobRole());
        }
        if (StringUtils.hasText(query.getSeniorityLevel())) {
            wrapper.eq(InterviewTemplateEntity::getSeniorityLevel, query.getSeniorityLevel());
        }
        Page<InterviewTemplateEntity> page = interviewTemplateMapper.selectPage(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        PageResponse<InterviewTemplateEntity> response = new PageResponse<>();
        response.setPage(page.getCurrent());
        response.setPageSize(page.getSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getRecords());
        return response;
    }

    public InterviewTemplateEntity createTemplate(InterviewTemplateUpsertRequest request) {
        if (interviewTemplateMapper.selectOne(new LambdaQueryWrapper<InterviewTemplateEntity>().eq(InterviewTemplateEntity::getTemplateCode, request.getTemplateCode())) != null) {
            throw new org.example.ai_interview.common.error.BusinessException("TEMPLATE_ALREADY_EXISTS", "模板编码已存在", HttpStatus.CONFLICT);
        }
        InterviewTemplateEntity entity = new InterviewTemplateEntity();
        entity.setTemplateCode(request.getTemplateCode());
        entity.setTemplateName(request.getTemplateName());
        entity.setTenantId(SecurityUtils.currentTenantId());
        entity.setJobRole(request.getJobRole());
        entity.setSeniorityLevel(request.getSeniorityLevel());
        entity.setStrategyJson(request.getStrategyJson());
        entity.setPromptProfile(request.getPromptProfile());
        entity.setStatus(request.getStatus());
        interviewTemplateMapper.insert(entity);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "CREATE", "TEMPLATE", String.valueOf(entity.getId()), "创建模板:" + request.getTemplateCode());
        return entity;
    }

    public InterviewTemplateEntity updateTemplate(Long id, InterviewTemplateUpsertRequest request) {
        InterviewTemplateEntity entity = interviewTemplateMapper.selectById(id);
        if (entity == null) {
            throw new org.example.ai_interview.common.error.BusinessException("TEMPLATE_NOT_FOUND", "模板不存在", HttpStatus.NOT_FOUND);
        }
        verifyTenantAccess(entity.getTenantId());
        entity.setTemplateCode(request.getTemplateCode());
        entity.setTemplateName(request.getTemplateName());
        entity.setJobRole(request.getJobRole());
        entity.setSeniorityLevel(request.getSeniorityLevel());
        entity.setStrategyJson(request.getStrategyJson());
        entity.setPromptProfile(request.getPromptProfile());
        entity.setStatus(request.getStatus());
        interviewTemplateMapper.updateById(entity);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "UPDATE", "TEMPLATE", String.valueOf(id), "更新模板:" + request.getTemplateCode());
        return entity;
    }

    public InterviewTemplateEntity getTemplate(Long id) {
        InterviewTemplateEntity entity = interviewTemplateMapper.selectById(id);
        if (entity == null) {
            throw new org.example.ai_interview.common.error.BusinessException("TEMPLATE_NOT_FOUND", "模板不存在", HttpStatus.NOT_FOUND);
        }
        verifyTenantAccess(entity.getTenantId());
        return entity;
    }

    public void updateTemplateStatus(List<Long> ids, String status) {
        for (Long id : ids) {
            InterviewTemplateEntity entity = interviewTemplateMapper.selectById(id);
            if (entity != null) {
                verifyTenantAccess(entity.getTenantId());
                entity.setStatus(status);
                interviewTemplateMapper.updateById(entity);
            }
        }
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "BATCH_STATUS", "TEMPLATE", ids.toString(), "批量更新模板状态为:" + status);
    }

    public void deleteTemplate(Long id) {
        InterviewTemplateEntity entity = interviewTemplateMapper.selectById(id);
        if (entity == null) {
            throw new org.example.ai_interview.common.error.BusinessException("TEMPLATE_NOT_FOUND", "模板不存在", HttpStatus.NOT_FOUND);
        }
        verifyTenantAccess(entity.getTenantId());
        if (interviewSessionRepository.findSessionCountByTemplateId(id) > 0L) {
            throw new org.example.ai_interview.common.error.BusinessException("TEMPLATE_IN_USE", "模板已被面试会话引用，不能删除", HttpStatus.CONFLICT);
        }
        interviewTemplateMapper.deleteById(id);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "DELETE", "TEMPLATE", String.valueOf(id), "删除模板");
    }

    public void deleteTemplates(List<Long> ids) {
        for (Long id : ids) {
            InterviewTemplateEntity entity = interviewTemplateMapper.selectById(id);
            if (entity != null) {
                verifyTenantAccess(entity.getTenantId());
            }
            if (interviewSessionRepository.findSessionCountByTemplateId(id) > 0L) {
                throw new org.example.ai_interview.common.error.BusinessException("TEMPLATE_IN_USE", "存在被面试会话引用的模板，不能批量删除", HttpStatus.CONFLICT);
            }
        }
        interviewTemplateMapper.deleteByIds(ids);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "BATCH_DELETE", "TEMPLATE", ids.toString(), "批量删除模板");
    }

    private void verifyTenantAccess(Long entityTenantId) {
        Long currentTenantId = SecurityUtils.currentTenantId();
        if (currentTenantId != null && entityTenantId != null && !currentTenantId.equals(entityTenantId)) {
            throw new org.example.ai_interview.common.error.BusinessException("TENANT_ACCESS_DENIED", "不能访问其他租户的数据", HttpStatus.FORBIDDEN);
        }
    }
}
