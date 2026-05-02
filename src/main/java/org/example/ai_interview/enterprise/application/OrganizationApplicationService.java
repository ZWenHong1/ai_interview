package org.example.ai_interview.enterprise.application;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.common.dto.AdminPageQuery;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.common.security.SecurityUtils;
import org.example.ai_interview.auth.domain.UserEntity;
import org.example.ai_interview.auth.infrastructure.mapper.UserMapper;
import org.example.ai_interview.enterprise.domain.OrganizationEntity;
import org.example.ai_interview.enterprise.infrastructure.mapper.OrganizationMapper;
import org.example.ai_interview.enterprise.interfaces.dto.OrganizationUpsertRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/*
 * 企业组织应用服务。
 */
@Service
public class OrganizationApplicationService {

    private final OrganizationMapper organizationMapper;
    private final UserMapper userMapper;
    private final AuditLogApplicationService auditLogApplicationService;

    public OrganizationApplicationService(
            OrganizationMapper organizationMapper,
            UserMapper userMapper,
            AuditLogApplicationService auditLogApplicationService
    ) {
        this.organizationMapper = organizationMapper;
        this.userMapper = userMapper;
        this.auditLogApplicationService = auditLogApplicationService;
    }

    public PageResponse<OrganizationEntity> listOrganizations(AdminPageQuery query) {
        LambdaQueryWrapper<OrganizationEntity> wrapper = new LambdaQueryWrapper<OrganizationEntity>()
                .orderByDesc(OrganizationEntity::getId);
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(item -> item.like(OrganizationEntity::getOrgCode, query.getKeyword())
                    .or().like(OrganizationEntity::getOrgName, query.getKeyword()));
        }
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(OrganizationEntity::getStatus, query.getStatus());
        }
        Page<OrganizationEntity> page = organizationMapper.selectPage(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        PageResponse<OrganizationEntity> response = new PageResponse<>();
        response.setPage(page.getCurrent());
        response.setPageSize(page.getSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getRecords());
        return response;
    }

    public OrganizationEntity createOrganization(OrganizationUpsertRequest request) {
        if (organizationMapper.selectOne(new LambdaQueryWrapper<OrganizationEntity>().eq(OrganizationEntity::getOrgCode, request.getOrgCode())) != null) {
            throw new BusinessException("ORGANIZATION_ALREADY_EXISTS", "组织编码已存在", HttpStatus.CONFLICT);
        }
        OrganizationEntity entity = new OrganizationEntity();
        entity.setOrgCode(request.getOrgCode());
        entity.setOrgName(request.getOrgName());
        entity.setStatus(request.getStatus());
        organizationMapper.insert(entity);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "CREATE", "ORGANIZATION", String.valueOf(entity.getId()), "创建组织:" + request.getOrgCode());
        return entity;
    }

    public OrganizationEntity updateOrganization(Long id, OrganizationUpsertRequest request) {
        OrganizationEntity entity = organizationMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("ORGANIZATION_NOT_FOUND", "组织不存在", HttpStatus.NOT_FOUND);
        }
        entity.setOrgCode(request.getOrgCode());
        entity.setOrgName(request.getOrgName());
        entity.setStatus(request.getStatus());
        organizationMapper.updateById(entity);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "UPDATE", "ORGANIZATION", String.valueOf(id), "更新组织:" + request.getOrgCode());
        return entity;
    }

    public OrganizationEntity getOrganization(Long id) {
        OrganizationEntity entity = organizationMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("ORGANIZATION_NOT_FOUND", "组织不存在", HttpStatus.NOT_FOUND);
        }
        return entity;
    }

    public void updateOrganizationStatus(List<Long> ids, String status) {
        for (Long id : ids) {
            OrganizationEntity entity = organizationMapper.selectById(id);
            if (entity != null) {
                entity.setStatus(status);
                organizationMapper.updateById(entity);
            }
        }
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "BATCH_STATUS", "ORGANIZATION", ids.toString(), "批量更新组织状态为:" + status);
    }

    public void deleteOrganization(Long id) {
        if (organizationMapper.selectById(id) == null) {
            throw new BusinessException("ORGANIZATION_NOT_FOUND", "组织不存在", HttpStatus.NOT_FOUND);
        }
        if (userMapper.selectCount(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getOrganizationId, id)) > 0) {
            throw new BusinessException("ORGANIZATION_IN_USE", "组织下仍有用户，不能删除", HttpStatus.CONFLICT);
        }
        organizationMapper.deleteById(id);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "DELETE", "ORGANIZATION", String.valueOf(id), "删除组织");
    }

    public void deleteOrganizations(List<Long> ids) {
        for (Long id : ids) {
            if (userMapper.selectCount(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getOrganizationId, id)) > 0) {
                throw new BusinessException("ORGANIZATION_IN_USE", "存在仍绑定用户的组织，不能批量删除", HttpStatus.CONFLICT);
            }
        }
        organizationMapper.deleteByIds(ids);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "BATCH_DELETE", "ORGANIZATION", ids.toString(), "批量删除组织");
    }
}
