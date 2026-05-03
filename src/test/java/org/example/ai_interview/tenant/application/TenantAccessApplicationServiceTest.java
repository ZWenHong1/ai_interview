package org.example.ai_interview.tenant.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.auth.domain.UserEntity;
import org.example.ai_interview.auth.infrastructure.mapper.UserMapper;
import org.example.ai_interview.auth.interfaces.dto.AuthTokenResponse;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.common.security.JwtService;
import org.example.ai_interview.tenant.domain.TenantEntity;
import org.example.ai_interview.tenant.domain.TenantUserRelEntity;
import org.example.ai_interview.tenant.infrastructure.mapper.TenantMapper;
import org.example.ai_interview.tenant.infrastructure.mapper.TenantUserRelMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/*
 * 租户访问应用服务测试。
 *
 * CTO 视角：
 * 真正可用的多租户后台，不只是有租户主表，而是用户能被绑定、能看到自己可访问的租户、能切换默认租户。
 */
class TenantAccessApplicationServiceTest {

    /*
     * 当前用户应该能查询到自己可访问的租户列表。
     */
    @Test
    void listAccessibleTenants_shouldReturnTenantListOfCurrentUser() {
        /* 准备依赖桩。 */
        TenantMapper tenantMapper = mock(TenantMapper.class);
        TenantUserRelMapper tenantUserRelMapper = mock(TenantUserRelMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        JwtService jwtService = mock(JwtService.class);
        AuditLogApplicationService auditLogApplicationService = mock(AuditLogApplicationService.class);

        /* 构造用户与租户绑定。 */
        UserEntity user = new UserEntity();
        user.setId(1L);
        user.setUsername("admin");
        when(userMapper.selectOne(any())).thenReturn(user);

        TenantUserRelEntity rel = new TenantUserRelEntity();
        rel.setTenantId(10L);
        rel.setIsDefault(1);
        when(tenantUserRelMapper.selectList(any())).thenReturn(List.of(rel));

        TenantEntity tenant = new TenantEntity();
        tenant.setId(10L);
        tenant.setTenantCode("default-tenant");
        tenant.setTenantName("默认租户");
        when(tenantMapper.selectById(10L)).thenReturn(tenant);

        /* 构造服务并执行。 */
        TenantAccessApplicationService service = new TenantAccessApplicationService(
                tenantMapper,
                tenantUserRelMapper,
                userMapper,
                jwtService,
                auditLogApplicationService
        );

        /* 断言结果。 */
        assertEquals(1, service.listAccessibleTenants("admin").size());
        assertEquals("default-tenant", service.listAccessibleTenants("admin").get(0).getTenantCode());
    }

    /*
     * 切换默认租户时应该同时更新用户默认租户并返回新 token。
     */
    @Test
    void switchDefaultTenant_shouldUpdateUserTenantAndReturnNewToken() {
        /* 准备依赖桩。 */
        TenantMapper tenantMapper = mock(TenantMapper.class);
        TenantUserRelMapper tenantUserRelMapper = mock(TenantUserRelMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        JwtService jwtService = mock(JwtService.class);
        AuditLogApplicationService auditLogApplicationService = mock(AuditLogApplicationService.class);

        /* 构造用户。 */
        UserEntity user = new UserEntity();
        user.setId(1L);
        user.setUsername("admin");
        user.setDisplayName("管理员");
        user.setRole("ADMIN");
        user.setTenantId(10L);
        when(userMapper.selectOne(any())).thenReturn(user);

        /* 构造租户关系和目标租户。 */
        TenantUserRelEntity rel = new TenantUserRelEntity();
        rel.setTenantId(20L);
        rel.setUserId(1L);
        rel.setIsDefault(0);
        when(tenantUserRelMapper.selectOne(any())).thenReturn(rel);
        when(tenantUserRelMapper.selectList(any())).thenReturn(List.of(rel));
        when(jwtService.generateAccessToken("admin", "ADMIN", 20L)).thenReturn("new-token");
        doAnswer(invocation -> null).when(userMapper).updateById(any(UserEntity.class));
        doAnswer(invocation -> null).when(tenantUserRelMapper).updateById(any(TenantUserRelEntity.class));

        /* 构造服务并执行。 */
        TenantAccessApplicationService service = new TenantAccessApplicationService(
                tenantMapper,
                tenantUserRelMapper,
                userMapper,
                jwtService,
                auditLogApplicationService
        );
        AuthTokenResponse response = service.switchDefaultTenant("admin", 20L);

        /* 断言切换成功。 */
        assertEquals("new-token", response.getAccessToken());
        assertEquals(20L, response.getTenantId());
        verify(userMapper).updateById(any(UserEntity.class));
        verify(tenantUserRelMapper).updateById(any(TenantUserRelEntity.class));
    }

    /*
     * 租户绑定不存在时不能切换默认租户。
     */
    @Test
    void switchDefaultTenant_shouldRejectUnboundTenant() {
        /* 准备依赖桩。 */
        TenantMapper tenantMapper = mock(TenantMapper.class);
        TenantUserRelMapper tenantUserRelMapper = mock(TenantUserRelMapper.class);
        UserMapper userMapper = mock(UserMapper.class);
        JwtService jwtService = mock(JwtService.class);
        AuditLogApplicationService auditLogApplicationService = mock(AuditLogApplicationService.class);

        /* 构造用户，但没有对应租户绑定关系。 */
        UserEntity user = new UserEntity();
        user.setId(1L);
        user.setUsername("admin");
        when(userMapper.selectOne(any())).thenReturn(user);
        when(tenantUserRelMapper.selectOne(any())).thenReturn(null);

        /* 构造服务并断言拒绝切换。 */
        TenantAccessApplicationService service = new TenantAccessApplicationService(
                tenantMapper,
                tenantUserRelMapper,
                userMapper,
                jwtService,
                auditLogApplicationService
        );
        BusinessException exception = assertThrows(BusinessException.class, () -> service.switchDefaultTenant("admin", 99L));
        assertEquals("TENANT_ACCESS_DENIED", exception.getCode());
    }
}
