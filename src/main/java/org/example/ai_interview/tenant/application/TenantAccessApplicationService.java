package org.example.ai_interview.tenant.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.auth.domain.UserEntity;
import org.example.ai_interview.auth.infrastructure.mapper.UserMapper;
import org.example.ai_interview.auth.interfaces.dto.AuthTokenResponse;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.common.security.JwtService;
import org.example.ai_interview.common.security.SecurityUtils;
import org.example.ai_interview.tenant.domain.TenantEntity;
import org.example.ai_interview.tenant.domain.TenantUserRelEntity;
import org.example.ai_interview.tenant.infrastructure.mapper.TenantMapper;
import org.example.ai_interview.tenant.infrastructure.mapper.TenantUserRelMapper;
import org.example.ai_interview.tenant.interfaces.dto.TenantAccessResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/*
 * 租户访问应用服务。
 *
 * CTO 视角：
 * 这是多租户真正可用的入口层，负责“我能访问哪些租户”和“切换默认租户”这两类用户操作。
 */
@Service
public class TenantAccessApplicationService {

    private final TenantMapper tenantMapper;
    private final TenantUserRelMapper tenantUserRelMapper;
    private final UserMapper userMapper;
    private final JwtService jwtService;
    private final AuditLogApplicationService auditLogApplicationService;

    public TenantAccessApplicationService(
            TenantMapper tenantMapper,
            TenantUserRelMapper tenantUserRelMapper,
            UserMapper userMapper,
            JwtService jwtService,
            AuditLogApplicationService auditLogApplicationService
    ) {
        this.tenantMapper = tenantMapper;
        this.tenantUserRelMapper = tenantUserRelMapper;
        this.userMapper = userMapper;
        this.jwtService = jwtService;
        this.auditLogApplicationService = auditLogApplicationService;
    }

    /*
     * 查询当前用户可访问租户列表。
     *
     * @param username 当前用户名
     * @return 可访问租户列表
     */
    public List<TenantAccessResponse> listAccessibleTenants(String username) {
        UserEntity user = findUser(username);
        List<TenantUserRelEntity> relations = tenantUserRelMapper.selectList(
                new LambdaQueryWrapper<TenantUserRelEntity>().eq(TenantUserRelEntity::getUserId, user.getId())
        );
        List<TenantAccessResponse> responses = new ArrayList<>();
        for (TenantUserRelEntity relation : relations) {
            TenantEntity tenant = tenantMapper.selectById(relation.getTenantId());
            if (tenant == null) {
                continue;
            }
            TenantAccessResponse response = new TenantAccessResponse();
            response.setTenantId(tenant.getId());
            response.setTenantCode(tenant.getTenantCode());
            response.setTenantName(tenant.getTenantName());
            response.setPackageName(tenant.getPackageName());
            response.setStatus(tenant.getStatus());
            response.setIsDefault(relation.getIsDefault() != null && relation.getIsDefault() == 1);
            responses.add(response);
        }
        return responses;
    }

    /*
     * 切换当前用户默认租户。
     *
     * @param username 当前用户名
     * @param tenantId 目标租户 ID
     * @return 新认证结果
     */
    public AuthTokenResponse switchDefaultTenant(String username, Long tenantId) {
        UserEntity user = findUser(username);
        TenantUserRelEntity currentRelation = tenantUserRelMapper.selectOne(new LambdaQueryWrapper<TenantUserRelEntity>()
                .eq(TenantUserRelEntity::getUserId, user.getId())
                .eq(TenantUserRelEntity::getTenantId, tenantId));
        if (currentRelation == null) {
            throw new BusinessException("TENANT_ACCESS_DENIED", "当前用户未绑定该租户，不能切换", HttpStatus.FORBIDDEN);
        }

        List<TenantUserRelEntity> relations = tenantUserRelMapper.selectList(
                new LambdaQueryWrapper<TenantUserRelEntity>().eq(TenantUserRelEntity::getUserId, user.getId())
        );
        for (TenantUserRelEntity relation : relations) {
            relation.setIsDefault(relation.getTenantId().equals(tenantId) ? 1 : 0);
            tenantUserRelMapper.updateById(relation);
        }

        user.setTenantId(tenantId);
        userMapper.updateById(user);
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "SWITCH_TENANT", "USER", String.valueOf(user.getId()), "切换默认租户为:" + tenantId);

        AuthTokenResponse response = new AuthTokenResponse();
        response.setAccessToken(jwtService.generateAccessToken(user.getUsername(), user.getRole(), tenantId));
        response.setTokenType("Bearer");
        response.setUsername(user.getUsername());
        response.setDisplayName(user.getDisplayName());
        response.setRole(user.getRole());
        response.setTenantId(tenantId);
        return response;
    }

    /*
     * 将用户绑定到指定租户。
     *
     * @param tenantId 租户 ID
     * @param userIds 用户 ID 列表
     * @param defaultUserId 默认租户用户 ID
     */
    public void assignUsers(Long tenantId, List<Long> userIds, Long defaultUserId) {
        if (tenantMapper.selectById(tenantId) == null) {
            throw new BusinessException("TENANT_NOT_FOUND", "租户不存在", HttpStatus.NOT_FOUND);
        }
        tenantUserRelMapper.delete(new LambdaQueryWrapper<TenantUserRelEntity>().eq(TenantUserRelEntity::getTenantId, tenantId));
        for (Long userId : userIds) {
            UserEntity user = userMapper.selectById(userId);
            if (user == null) {
                throw new BusinessException("USER_NOT_FOUND", "用户不存在", HttpStatus.NOT_FOUND);
            }
            TenantUserRelEntity relation = new TenantUserRelEntity();
            relation.setTenantId(tenantId);
            relation.setUserId(userId);
            relation.setIsDefault(userId.equals(defaultUserId) ? 1 : 0);
            tenantUserRelMapper.insert(relation);
            if (userId.equals(defaultUserId)) {
                user.setTenantId(tenantId);
                userMapper.updateById(user);
            }
        }
        auditLogApplicationService.record(SecurityUtils.currentUsername(), SecurityUtils.currentRole(), "ASSIGN_USER", "TENANT", String.valueOf(tenantId), "绑定租户用户");
    }

    /*
     * 查询当前用户。
     *
     * @param username 用户名
     * @return 用户实体
     */
    private UserEntity findUser(String username) {
        UserEntity user = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, username));
        if (user == null) {
            throw new BusinessException("USER_NOT_FOUND", "用户不存在", HttpStatus.NOT_FOUND);
        }
        return user;
    }
}
