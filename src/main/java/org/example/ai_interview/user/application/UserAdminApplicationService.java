package org.example.ai_interview.user.application;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.auth.domain.UserEntity;
import org.example.ai_interview.auth.infrastructure.mapper.UserMapper;
import org.example.ai_interview.common.dto.AdminPageQuery;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.common.security.SecurityUtils;
import org.example.ai_interview.interview.infrastructure.InterviewSessionRepository;
import org.example.ai_interview.rbac.domain.RoleEntity;
import org.example.ai_interview.rbac.domain.UserRoleRelEntity;
import org.example.ai_interview.rbac.infrastructure.mapper.RoleMapper;
import org.example.ai_interview.rbac.infrastructure.mapper.UserRoleRelMapper;
import org.example.ai_interview.user.interfaces.dto.UserPageQuery;
import org.example.ai_interview.user.interfaces.dto.UserUpsertRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

/*
 * 用户后台应用服务。
 */
@Service
public class UserAdminApplicationService {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final UserRoleRelMapper userRoleRelMapper;
    private final InterviewSessionRepository interviewSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogApplicationService auditLogApplicationService;

    public UserAdminApplicationService(
            UserMapper userMapper,
            RoleMapper roleMapper,
            UserRoleRelMapper userRoleRelMapper,
            InterviewSessionRepository interviewSessionRepository,
            PasswordEncoder passwordEncoder,
            AuditLogApplicationService auditLogApplicationService
    ) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.userRoleRelMapper = userRoleRelMapper;
        this.interviewSessionRepository = interviewSessionRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogApplicationService = auditLogApplicationService;
    }

    public PageResponse<UserEntity> listUsers(UserPageQuery query) {
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<UserEntity>()
                .orderByDesc(UserEntity::getId);
        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(item -> item.like(UserEntity::getUsername, query.getKeyword())
                    .or().like(UserEntity::getDisplayName, query.getKeyword())
                    .or().like(UserEntity::getExternalId, query.getKeyword()));
        }
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(UserEntity::getStatus, query.getStatus());
        }
        if (StringUtils.hasText(query.getRoleCode())) {
            wrapper.eq(UserEntity::getRole, query.getRoleCode());
        }
        if (query.getOrganizationId() != null) {
            wrapper.eq(UserEntity::getOrganizationId, query.getOrganizationId());
        }
        Page<UserEntity> page = userMapper.selectPage(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        PageResponse<UserEntity> response = new PageResponse<>();
        response.setPage(page.getCurrent());
        response.setPageSize(page.getSize());
        response.setTotal(page.getTotal());
        response.setItems(page.getRecords());
        return response;
    }

    public UserEntity createUser(UserUpsertRequest request) {
        if (userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, request.getUsername())) != null) {
            throw new BusinessException("USER_ALREADY_EXISTS", "用户名已存在", HttpStatus.CONFLICT);
        }

        UserEntity entity = new UserEntity();
        entity.setExternalId("user-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        entity.setUsername(request.getUsername());
        entity.setDisplayName(request.getDisplayName());
        entity.setPasswordHash(passwordEncoder.encode(request.getPassword() == null || request.getPassword().isBlank() ? "ChangeMe123!" : request.getPassword()));
        entity.setRole(request.getRoleCodes().isEmpty() ? "CANDIDATE" : request.getRoleCodes().get(0));
        entity.setStatus(request.getStatus());
        userMapper.insert(entity);
        refreshUserRoles(entity.getId(), request.getRoleCodes());
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "CREATE", "USER", String.valueOf(entity.getId()), "创建用户:" + request.getUsername());
        return entity;
    }

    public UserEntity updateUser(Long id, UserUpsertRequest request) {
        UserEntity entity = userMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("USER_NOT_FOUND", "用户不存在", HttpStatus.NOT_FOUND);
        }
        entity.setUsername(request.getUsername());
        entity.setDisplayName(request.getDisplayName());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            entity.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }
        entity.setRole(request.getRoleCodes().isEmpty() ? entity.getRole() : request.getRoleCodes().get(0));
        entity.setStatus(request.getStatus());
        userMapper.updateById(entity);
        refreshUserRoles(id, request.getRoleCodes());
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "UPDATE", "USER", String.valueOf(id), "更新用户:" + request.getUsername());
        return entity;
    }

    public UserEntity getUser(Long id) {
        UserEntity entity = userMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("USER_NOT_FOUND", "用户不存在", HttpStatus.NOT_FOUND);
        }
        return entity;
    }

    public void updateUserStatus(List<Long> ids, String status) {
        for (Long id : ids) {
            UserEntity entity = userMapper.selectById(id);
            if (entity != null) {
                entity.setStatus(status);
                userMapper.updateById(entity);
            }
        }
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "BATCH_STATUS", "USER", ids.toString(), "批量更新用户状态为:" + status);
    }

    public void deleteUser(Long id) {
        UserEntity entity = userMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("USER_NOT_FOUND", "用户不存在", HttpStatus.NOT_FOUND);
        }
        if ("admin".equalsIgnoreCase(entity.getUsername())) {
            throw new BusinessException("USER_PROTECTED", "默认管理员账号受保护，不能删除", HttpStatus.CONFLICT);
        }
        if (interviewSessionRepository.findSessionCountByCandidateId(id) > 0) {
            throw new BusinessException("USER_IN_USE", "用户已有面试会话记录，不能删除", HttpStatus.CONFLICT);
        }
        userRoleRelMapper.delete(new LambdaQueryWrapper<UserRoleRelEntity>().eq(UserRoleRelEntity::getUserId, id));
        userMapper.deleteById(id);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "DELETE", "USER", String.valueOf(id), "删除用户");
    }

    public void deleteUsers(List<Long> ids) {
        for (Long id : ids) {
            UserEntity entity = userMapper.selectById(id);
            if (entity != null && "admin".equalsIgnoreCase(entity.getUsername())) {
                throw new BusinessException("USER_PROTECTED", "默认管理员账号受保护，不能批量删除", HttpStatus.CONFLICT);
            }
            if (interviewSessionRepository.findSessionCountByCandidateId(id) > 0) {
                throw new BusinessException("USER_IN_USE", "存在已有面试会话记录的用户，不能批量删除", HttpStatus.CONFLICT);
            }
            userRoleRelMapper.delete(new LambdaQueryWrapper<UserRoleRelEntity>().eq(UserRoleRelEntity::getUserId, id));
        }
        userMapper.deleteByIds(ids);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "BATCH_DELETE", "USER", ids.toString(), "批量删除用户");
    }

    private void refreshUserRoles(Long userId, List<String> roleCodes) {
        userRoleRelMapper.delete(new LambdaQueryWrapper<UserRoleRelEntity>().eq(UserRoleRelEntity::getUserId, userId));
        for (String roleCode : roleCodes) {
            RoleEntity role = roleMapper.selectOne(new LambdaQueryWrapper<RoleEntity>().eq(RoleEntity::getRoleCode, roleCode));
            if (role != null) {
                UserRoleRelEntity rel = new UserRoleRelEntity();
                rel.setUserId(userId);
                rel.setRoleId(role.getId());
                userRoleRelMapper.insert(rel);
            }
        }
    }
}
