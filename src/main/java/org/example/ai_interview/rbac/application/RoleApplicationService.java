package org.example.ai_interview.rbac.application;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.common.dto.AdminPageQuery;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.common.security.SecurityUtils;
import org.example.ai_interview.rbac.domain.PermissionEntity;
import org.example.ai_interview.rbac.domain.RoleEntity;
import org.example.ai_interview.rbac.domain.RolePermissionRelEntity;
import org.example.ai_interview.rbac.infrastructure.mapper.PermissionMapper;
import org.example.ai_interview.rbac.infrastructure.mapper.RoleMapper;
import org.example.ai_interview.rbac.infrastructure.mapper.RolePermissionRelMapper;
import org.example.ai_interview.rbac.infrastructure.mapper.UserRoleRelMapper;
import org.example.ai_interview.rbac.interfaces.dto.RoleUpsertRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/*
 * 角色应用服务。
 */
@Service
public class RoleApplicationService {

    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;
    private final RolePermissionRelMapper rolePermissionRelMapper;
    private final UserRoleRelMapper userRoleRelMapper;
    private final AuditLogApplicationService auditLogApplicationService;

    public RoleApplicationService(
            RoleMapper roleMapper,
            PermissionMapper permissionMapper,
            RolePermissionRelMapper rolePermissionRelMapper,
            UserRoleRelMapper userRoleRelMapper,
            AuditLogApplicationService auditLogApplicationService
    ) {
        this.roleMapper = roleMapper;
        this.permissionMapper = permissionMapper;
        this.rolePermissionRelMapper = rolePermissionRelMapper;
        this.userRoleRelMapper = userRoleRelMapper;
        this.auditLogApplicationService = auditLogApplicationService;
    }

    public PageResponse<RoleEntity> listRoles(AdminPageQuery query) {
        LambdaQueryWrapper<RoleEntity> wrapper = new LambdaQueryWrapper<RoleEntity>()
                .orderByAsc(RoleEntity::getRoleCode);
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(item -> item.like(RoleEntity::getRoleCode, query.getKeyword())
                    .or().like(RoleEntity::getRoleName, query.getKeyword()));
        }
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(RoleEntity::getStatus, query.getStatus());
        }
        Page<RoleEntity> page = roleMapper.selectPage(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        PageResponse<RoleEntity> response = new PageResponse<>();
        response.setPage(page.getCurrent());
        response.setPageSize(page.getSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getRecords());
        return response;
    }

    public RoleEntity createRole(RoleUpsertRequest request) {
        if (roleMapper.selectOne(new LambdaQueryWrapper<RoleEntity>().eq(RoleEntity::getRoleCode, request.getRoleCode())) != null) {
            throw new BusinessException("ROLE_ALREADY_EXISTS", "角色编码已存在", HttpStatus.CONFLICT);
        }
        RoleEntity entity = new RoleEntity();
        entity.setRoleCode(request.getRoleCode());
        entity.setRoleName(request.getRoleName());
        entity.setDescriptionText(request.getDescriptionText());
        entity.setStatus(request.getStatus());
        roleMapper.insert(entity);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "CREATE", "ROLE", String.valueOf(entity.getId()), "创建角色:" + request.getRoleCode());
        return entity;
    }

    public RoleEntity updateRole(Long id, RoleUpsertRequest request) {
        RoleEntity entity = roleMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("ROLE_NOT_FOUND", "角色不存在", HttpStatus.NOT_FOUND);
        }
        entity.setRoleCode(request.getRoleCode());
        entity.setRoleName(request.getRoleName());
        entity.setDescriptionText(request.getDescriptionText());
        entity.setStatus(request.getStatus());
        roleMapper.updateById(entity);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "UPDATE", "ROLE", String.valueOf(id), "更新角色:" + request.getRoleCode());
        return entity;
    }

    public RoleEntity getRole(Long id) {
        RoleEntity entity = roleMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("ROLE_NOT_FOUND", "角色不存在", HttpStatus.NOT_FOUND);
        }
        return entity;
    }

    public void updateRoleStatus(List<Long> ids, String status) {
        for (Long id : ids) {
            RoleEntity entity = roleMapper.selectById(id);
            if (entity != null) {
                entity.setStatus(status);
                roleMapper.updateById(entity);
            }
        }
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "BATCH_STATUS", "ROLE", ids.toString(), "批量更新角色状态为:" + status);
    }

    public void deleteRole(Long id) {
        RoleEntity entity = roleMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("ROLE_NOT_FOUND", "角色不存在", HttpStatus.NOT_FOUND);
        }
        if ("ADMIN".equalsIgnoreCase(entity.getRoleCode()) || "CANDIDATE".equalsIgnoreCase(entity.getRoleCode())) {
            throw new BusinessException("ROLE_PROTECTED", "系统内置角色受保护，不能删除", HttpStatus.CONFLICT);
        }
        if (userRoleRelMapper.selectCount(new LambdaQueryWrapper<org.example.ai_interview.rbac.domain.UserRoleRelEntity>().eq(org.example.ai_interview.rbac.domain.UserRoleRelEntity::getRoleId, id)) > 0) {
            throw new BusinessException("ROLE_IN_USE", "角色已被用户绑定，不能删除", HttpStatus.CONFLICT);
        }
        rolePermissionRelMapper.delete(new LambdaQueryWrapper<RolePermissionRelEntity>().eq(RolePermissionRelEntity::getRoleId, id));
        roleMapper.deleteById(id);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "DELETE", "ROLE", String.valueOf(id), "删除角色");
    }

    public void deleteRoles(List<Long> ids) {
        for (Long id : ids) {
            RoleEntity entity = roleMapper.selectById(id);
            if (entity != null && ("ADMIN".equalsIgnoreCase(entity.getRoleCode()) || "CANDIDATE".equalsIgnoreCase(entity.getRoleCode()))) {
                throw new BusinessException("ROLE_PROTECTED", "存在系统内置角色，不能批量删除", HttpStatus.CONFLICT);
            }
            if (userRoleRelMapper.selectCount(new LambdaQueryWrapper<org.example.ai_interview.rbac.domain.UserRoleRelEntity>().eq(org.example.ai_interview.rbac.domain.UserRoleRelEntity::getRoleId, id)) > 0) {
                throw new BusinessException("ROLE_IN_USE", "存在已被用户绑定的角色，不能批量删除", HttpStatus.CONFLICT);
            }
            rolePermissionRelMapper.delete(new LambdaQueryWrapper<RolePermissionRelEntity>().eq(RolePermissionRelEntity::getRoleId, id));
        }
        roleMapper.deleteByIds(ids);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "BATCH_DELETE", "ROLE", ids.toString(), "批量删除角色");
    }

    public void assignPermissions(Long roleId, List<String> permissionCodes) {
        if (roleMapper.selectById(roleId) == null) {
            throw new BusinessException("ROLE_NOT_FOUND", "角色不存在", HttpStatus.NOT_FOUND);
        }
        rolePermissionRelMapper.delete(new LambdaQueryWrapper<RolePermissionRelEntity>().eq(RolePermissionRelEntity::getRoleId, roleId));
        for (String permissionCode : permissionCodes) {
            PermissionEntity permission = permissionMapper.selectOne(new LambdaQueryWrapper<PermissionEntity>()
                    .eq(PermissionEntity::getPermissionCode, permissionCode));
            if (permission != null) {
                RolePermissionRelEntity rel = new RolePermissionRelEntity();
                rel.setRoleId(roleId);
                rel.setPermissionId(permission.getId());
                rolePermissionRelMapper.insert(rel);
            }
        }
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "ASSIGN_PERMISSION", "ROLE", String.valueOf(roleId), "绑定角色权限");
    }
}
