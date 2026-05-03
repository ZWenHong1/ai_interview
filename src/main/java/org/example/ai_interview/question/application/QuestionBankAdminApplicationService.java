package org.example.ai_interview.question.application;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.common.dto.AdminPageQuery;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.security.SecurityUtils;
import org.example.ai_interview.question.domain.QuestionBankEntity;
import org.example.ai_interview.question.infrastructure.mapper.QuestionBankMapper;
import org.example.ai_interview.question.interfaces.dto.QuestionBankPageQuery;
import org.example.ai_interview.question.interfaces.dto.QuestionBankUpsertRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/*
 * 题库后台应用服务。
 */
@Service
public class QuestionBankAdminApplicationService {

    private final QuestionBankMapper questionBankMapper;
    private final AuditLogApplicationService auditLogApplicationService;

    public QuestionBankAdminApplicationService(QuestionBankMapper questionBankMapper, AuditLogApplicationService auditLogApplicationService) {
        this.questionBankMapper = questionBankMapper;
        this.auditLogApplicationService = auditLogApplicationService;
    }

    public PageResponse<QuestionBankEntity> listQuestions(QuestionBankPageQuery query) {
        LambdaQueryWrapper<QuestionBankEntity> wrapper = new LambdaQueryWrapper<QuestionBankEntity>()
                .orderByDesc(QuestionBankEntity::getId);
        Long tenantId = SecurityUtils.currentTenantId();
        if (tenantId != null) {
            wrapper.eq(QuestionBankEntity::getTenantId, tenantId);
        }
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(item -> item.like(QuestionBankEntity::getQuestionCode, query.getKeyword())
                    .or().like(QuestionBankEntity::getContent, query.getKeyword())
                    .or().like(QuestionBankEntity::getJobRole, query.getKeyword()));
        }
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(QuestionBankEntity::getStatus, query.getStatus());
        }
        if (StringUtils.hasText(query.getJobRole())) {
            wrapper.eq(QuestionBankEntity::getJobRole, query.getJobRole());
        }
        if (StringUtils.hasText(query.getDifficulty())) {
            wrapper.eq(QuestionBankEntity::getDifficulty, query.getDifficulty());
        }
        if (StringUtils.hasText(query.getQuestionType())) {
            wrapper.eq(QuestionBankEntity::getQuestionType, query.getQuestionType());
        }
        Page<QuestionBankEntity> page = questionBankMapper.selectPage(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        PageResponse<QuestionBankEntity> response = new PageResponse<>();
        response.setPage(page.getCurrent());
        response.setPageSize(page.getSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getRecords());
        return response;
    }

    public QuestionBankEntity createQuestion(QuestionBankUpsertRequest request) {
        if (questionBankMapper.selectOne(new LambdaQueryWrapper<QuestionBankEntity>().eq(QuestionBankEntity::getQuestionCode, request.getQuestionCode())) != null) {
            throw new org.example.ai_interview.common.error.BusinessException("QUESTION_ALREADY_EXISTS", "题目编码已存在", HttpStatus.CONFLICT);
        }
        QuestionBankEntity entity = new QuestionBankEntity();
        entity.setQuestionCode(request.getQuestionCode());
        entity.setTenantId(SecurityUtils.currentTenantId());
        entity.setJobRole(request.getJobRole());
        entity.setDifficulty(request.getDifficulty());
        entity.setQuestionType(request.getQuestionType());
        entity.setContent(request.getContent());
        entity.setReferenceAnswer(request.getReferenceAnswer());
        entity.setStatus(request.getStatus());
        questionBankMapper.insert(entity);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "CREATE", "QUESTION", String.valueOf(entity.getId()), "创建题目:" + request.getQuestionCode());
        return entity;
    }

    public QuestionBankEntity updateQuestion(Long id, QuestionBankUpsertRequest request) {
        QuestionBankEntity entity = questionBankMapper.selectById(id);
        if (entity == null) {
            throw new org.example.ai_interview.common.error.BusinessException("QUESTION_NOT_FOUND", "题目不存在", HttpStatus.NOT_FOUND);
        }
        verifyTenantAccess(entity.getTenantId());
        entity.setQuestionCode(request.getQuestionCode());
        entity.setJobRole(request.getJobRole());
        entity.setDifficulty(request.getDifficulty());
        entity.setQuestionType(request.getQuestionType());
        entity.setContent(request.getContent());
        entity.setReferenceAnswer(request.getReferenceAnswer());
        entity.setStatus(request.getStatus());
        questionBankMapper.updateById(entity);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "UPDATE", "QUESTION", String.valueOf(id), "更新题目:" + request.getQuestionCode());
        return entity;
    }

    public QuestionBankEntity getQuestion(Long id) {
        QuestionBankEntity entity = questionBankMapper.selectById(id);
        if (entity == null) {
            throw new org.example.ai_interview.common.error.BusinessException("QUESTION_NOT_FOUND", "题目不存在", HttpStatus.NOT_FOUND);
        }
        verifyTenantAccess(entity.getTenantId());
        return entity;
    }

    public void updateQuestionStatus(List<Long> ids, String status) {
        for (Long id : ids) {
            QuestionBankEntity entity = questionBankMapper.selectById(id);
            if (entity != null) {
                verifyTenantAccess(entity.getTenantId());
                entity.setStatus(status);
                questionBankMapper.updateById(entity);
            }
        }
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "BATCH_STATUS", "QUESTION", ids.toString(), "批量更新题目状态为:" + status);
    }

    public void deleteQuestion(Long id) {
        QuestionBankEntity entity = questionBankMapper.selectById(id);
        if (entity == null) {
            throw new org.example.ai_interview.common.error.BusinessException("QUESTION_NOT_FOUND", "题目不存在", HttpStatus.NOT_FOUND);
        }
        verifyTenantAccess(entity.getTenantId());
        questionBankMapper.deleteById(id);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "DELETE", "QUESTION", String.valueOf(id), "删除题目");
    }

    public void deleteQuestions(List<Long> ids) {
        for (Long id : ids) {
            QuestionBankEntity entity = questionBankMapper.selectById(id);
            if (entity != null) {
                verifyTenantAccess(entity.getTenantId());
            }
        }
        questionBankMapper.deleteByIds(ids);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "BATCH_DELETE", "QUESTION", ids.toString(), "批量删除题目");
    }

    private void verifyTenantAccess(Long entityTenantId) {
        Long currentTenantId = SecurityUtils.currentTenantId();
        if (currentTenantId != null && entityTenantId != null && !currentTenantId.equals(entityTenantId)) {
            throw new org.example.ai_interview.common.error.BusinessException("TENANT_ACCESS_DENIED", "不能访问其他租户的数据", HttpStatus.FORBIDDEN);
        }
    }
}
