package org.example.ai_interview.rbac.application;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.common.dto.AdminPageQuery;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.common.security.SecurityUtils;
import org.example.ai_interview.rbac.domain.PermissionEntity;
import org.example.ai_interview.rbac.domain.RolePermissionRelEntity;
import org.example.ai_interview.rbac.infrastructure.mapper.PermissionMapper;
import org.example.ai_interview.rbac.infrastructure.mapper.RolePermissionRelMapper;
import org.example.ai_interview.rbac.interfaces.dto.PermissionUpsertRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/*
 * 权限应用服务。
 */
@Service
public class PermissionApplicationService {

    private final PermissionMapper permissionMapper;
    private final RolePermissionRelMapper rolePermissionRelMapper;
    private final AuditLogApplicationService auditLogApplicationService;

    public PermissionApplicationService(
            PermissionMapper permissionMapper,
            RolePermissionRelMapper rolePermissionRelMapper,
            AuditLogApplicationService auditLogApplicationService
    ) {
        this.permissionMapper = permissionMapper;
        this.rolePermissionRelMapper = rolePermissionRelMapper;
        this.auditLogApplicationService = auditLogApplicationService;
    }

    public PageResponse<PermissionEntity> listPermissions(AdminPageQuery query) {
        LambdaQueryWrapper<PermissionEntity> wrapper = new LambdaQueryWrapper<PermissionEntity>()
                .orderByAsc(PermissionEntity::getModuleCode)
                .orderByAsc(PermissionEntity::getPermissionCode);
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(item -> item.like(PermissionEntity::getPermissionCode, query.getKeyword())
                    .or().like(PermissionEntity::getPermissionName, query.getKeyword())
                    .or().like(PermissionEntity::getModuleCode, query.getKeyword()));
        }
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(PermissionEntity::getStatus, query.getStatus());
        }
        Page<PermissionEntity> page = permissionMapper.selectPage(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        PageResponse<PermissionEntity> response = new PageResponse<>();
        response.setPage(page.getCurrent());
        response.setPageSize(page.getSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getRecords());
        return response;
    }

    public PermissionEntity createPermission(PermissionUpsertRequest request) {
        if (permissionMapper.selectOne(new LambdaQueryWrapper<PermissionEntity>().eq(PermissionEntity::getPermissionCode, request.getPermissionCode())) != null) {
            throw new BusinessException("PERMISSION_ALREADY_EXISTS", "权限编码已存在", HttpStatus.CONFLICT);
        }
        PermissionEntity entity = new PermissionEntity();
        entity.setPermissionCode(request.getPermissionCode());
        entity.setPermissionName(request.getPermissionName());
        entity.setModuleCode(request.getModuleCode());
        entity.setDescriptionText(request.getDescriptionText());
        entity.setStatus(request.getStatus());
        permissionMapper.insert(entity);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "CREATE", "PERMISSION", String.valueOf(entity.getId()), "创建权限:" + request.getPermissionCode());
        return entity;
    }

    public PermissionEntity updatePermission(Long id, PermissionUpsertRequest request) {
        PermissionEntity entity = permissionMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("PERMISSION_NOT_FOUND", "权限不存在", HttpStatus.NOT_FOUND);
        }
        entity.setPermissionCode(request.getPermissionCode());
        entity.setPermissionName(request.getPermissionName());
        entity.setModuleCode(request.getModuleCode());
        entity.setDescriptionText(request.getDescriptionText());
        entity.setStatus(request.getStatus());
        permissionMapper.updateById(entity);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "UPDATE", "PERMISSION", String.valueOf(id), "更新权限:" + request.getPermissionCode());
        return entity;
    }

    public PermissionEntity getPermission(Long id) {
        PermissionEntity entity = permissionMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("PERMISSION_NOT_FOUND", "权限不存在", HttpStatus.NOT_FOUND);
        }
        return entity;
    }

    public void updatePermissionStatus(List<Long> ids, String status) {
        for (Long id : ids) {
            PermissionEntity entity = permissionMapper.selectById(id);
            if (entity != null) {
                entity.setStatus(status);
                permissionMapper.updateById(entity);
            }
        }
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "BATCH_STATUS", "PERMISSION", ids.toString(), "批量更新权限状态为:" + status);
    }

    public void deletePermission(Long id) {
        PermissionEntity entity = permissionMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("PERMISSION_NOT_FOUND", "权限不存在", HttpStatus.NOT_FOUND);
        }
        if (rolePermissionRelMapper.selectCount(new LambdaQueryWrapper<RolePermissionRelEntity>().eq(RolePermissionRelEntity::getPermissionId, id)) > 0) {
            throw new BusinessException("PERMISSION_IN_USE", "权限已绑定到角色，不能删除", HttpStatus.CONFLICT);
        }
        permissionMapper.deleteById(id);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "DELETE", "PERMISSION", String.valueOf(id), "删除权限");
    }

    public void deletePermissions(List<Long> ids) {
        for (Long id : ids) {
            if (rolePermissionRelMapper.selectCount(new LambdaQueryWrapper<RolePermissionRelEntity>().eq(RolePermissionRelEntity::getPermissionId, id)) > 0) {
                throw new BusinessException("PERMISSION_IN_USE", "存在绑定到角色的权限，不能批量删除", HttpStatus.CONFLICT);
            }
        }
        permissionMapper.deleteByIds(ids);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "BATCH_DELETE", "PERMISSION", ids.toString(), "批量删除权限");
    }
}
