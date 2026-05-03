package org.example.ai_interview.tenant.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.common.dto.AdminPageQuery;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.common.security.SecurityUtils;
import org.example.ai_interview.tenant.domain.TenantEntity;
import org.example.ai_interview.tenant.infrastructure.mapper.TenantMapper;
import org.example.ai_interview.tenant.infrastructure.mapper.TenantUserRelMapper;
import org.example.ai_interview.tenant.interfaces.dto.TenantUpsertRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/*
 * 租户应用服务。
 *
 * CTO 视角：
 * 租户主表是后续 SaaS 能力的顶层入口，必须先把主数据和基础约束建稳。
 */
@Service
public class TenantApplicationService {

    private final TenantMapper tenantMapper;
    private final TenantUserRelMapper tenantUserRelMapper;
    private final AuditLogApplicationService auditLogApplicationService;

    public TenantApplicationService(
            TenantMapper tenantMapper,
            TenantUserRelMapper tenantUserRelMapper,
            AuditLogApplicationService auditLogApplicationService
    ) {
        this.tenantMapper = tenantMapper;
        this.tenantUserRelMapper = tenantUserRelMapper;
        this.auditLogApplicationService = auditLogApplicationService;
    }

    public PageResponse<TenantEntity> listTenants(AdminPageQuery query) {
        LambdaQueryWrapper<TenantEntity> wrapper = new LambdaQueryWrapper<TenantEntity>()
                .orderByDesc(TenantEntity::getId);
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(item -> item.like(TenantEntity::getTenantCode, query.getKeyword())
                    .or().like(TenantEntity::getTenantName, query.getKeyword())
                    .or().like(TenantEntity::getPackageName, query.getKeyword()));
        }
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(TenantEntity::getStatus, query.getStatus());
        }
        Page<TenantEntity> page = tenantMapper.selectPage(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        PageResponse<TenantEntity> response = new PageResponse<>();
        response.setPage(page.getCurrent());
        response.setPageSize(page.getSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getRecords());
        return response;
    }

    public TenantEntity createTenant(TenantUpsertRequest request) {
        if (tenantMapper.selectOne(new LambdaQueryWrapper<TenantEntity>().eq(TenantEntity::getTenantCode, request.getTenantCode())) != null) {
            throw new BusinessException("TENANT_ALREADY_EXISTS", "租户编码已存在", HttpStatus.CONFLICT);
        }
        TenantEntity entity = new TenantEntity();
        applyTenantRequest(entity, request);
        tenantMapper.insert(entity);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "CREATE", "TENANT", String.valueOf(entity.getId()), "创建租户:" + request.getTenantCode());
        return entity;
    }

    public TenantEntity updateTenant(Long id, TenantUpsertRequest request) {
        TenantEntity entity = tenantMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("TENANT_NOT_FOUND", "租户不存在", HttpStatus.NOT_FOUND);
        }
        applyTenantRequest(entity, request);
        tenantMapper.updateById(entity);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "UPDATE", "TENANT", String.valueOf(id), "更新租户:" + request.getTenantCode());
        return entity;
    }

    public TenantEntity getTenant(Long id) {
        TenantEntity entity = tenantMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("TENANT_NOT_FOUND", "租户不存在", HttpStatus.NOT_FOUND);
        }
        return entity;
    }

    public void updateTenantStatus(List<Long> ids, String status) {
        for (Long id : ids) {
            TenantEntity entity = tenantMapper.selectById(id);
            if (entity != null) {
                entity.setStatus(status);
                tenantMapper.updateById(entity);
            }
        }
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "BATCH_STATUS", "TENANT", ids.toString(), "批量更新租户状态为:" + status);
    }

    public void deleteTenant(Long id) {
        TenantEntity entity = tenantMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("TENANT_NOT_FOUND", "租户不存在", HttpStatus.NOT_FOUND);
        }
        if ("default-tenant".equalsIgnoreCase(entity.getTenantCode())) {
            throw new BusinessException("TENANT_PROTECTED", "默认租户受保护，不能删除", HttpStatus.CONFLICT);
        }
        if (tenantUserRelMapper.selectCount(new LambdaQueryWrapper<org.example.ai_interview.tenant.domain.TenantUserRelEntity>().eq(org.example.ai_interview.tenant.domain.TenantUserRelEntity::getTenantId, id)) > 0) {
            throw new BusinessException("TENANT_IN_USE", "租户下仍有关联用户，不能删除", HttpStatus.CONFLICT);
        }
        tenantMapper.deleteById(id);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "DELETE", "TENANT", String.valueOf(id), "删除租户");
    }

    public void deleteTenants(List<Long> ids) {
        for (Long id : ids) {
            deleteTenant(id);
        }
    }

    private void applyTenantRequest(TenantEntity entity, TenantUpsertRequest request) {
        entity.setTenantCode(request.getTenantCode());
        entity.setTenantName(request.getTenantName());
        entity.setPackageName(request.getPackageName());
        entity.setContactName(request.getContactName());
        entity.setContactPhone(request.getContactPhone());
        entity.setStatus(request.getStatus());
        entity.setExpiresAt(request.getExpiresAt());
    }
}
