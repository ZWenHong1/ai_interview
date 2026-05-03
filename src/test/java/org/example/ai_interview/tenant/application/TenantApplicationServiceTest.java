package org.example.ai_interview.tenant.application;

import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.tenant.domain.TenantEntity;
import org.example.ai_interview.tenant.infrastructure.mapper.TenantMapper;
import org.example.ai_interview.tenant.infrastructure.mapper.TenantUserRelMapper;
import org.example.ai_interview.tenant.interfaces.dto.TenantUpsertRequest;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/*
 * 租户应用服务测试。
 *
 * CTO 视角：
 * 多租户不是加个 tenant_id 就结束，租户主表的唯一性和删除保护是基础约束。
 */
class TenantApplicationServiceTest {

    /*
     * 重复租户编码应该被拒绝。
     */
    @Test
    void createTenant_shouldRejectDuplicateTenantCode() {
        /* 准备租户相关依赖桩。 */
        TenantMapper tenantMapper = mock(TenantMapper.class);
        TenantUserRelMapper tenantUserRelMapper = mock(TenantUserRelMapper.class);
        AuditLogApplicationService auditLogApplicationService = mock(AuditLogApplicationService.class);

        /* 构造已存在租户。 */
        TenantEntity existingTenant = new TenantEntity();
        existingTenant.setTenantCode("default-tenant");
        when(tenantMapper.selectOne(any())).thenReturn(existingTenant);

        /* 构造应用服务。 */
        TenantApplicationService service = new TenantApplicationService(
                tenantMapper,
                tenantUserRelMapper,
                auditLogApplicationService
        );

        /* 构造请求并断言拒绝。 */
        TenantUpsertRequest request = new TenantUpsertRequest();
        request.setTenantCode("default-tenant");
        request.setTenantName("默认租户");
        request.setStatus("ACTIVE");
        request.setPackageName("ENTERPRISE");
        request.setExpiresAt(LocalDateTime.now().plusYears(1));
        BusinessException exception = assertThrows(BusinessException.class, () -> service.createTenant(request));
        assertEquals("TENANT_ALREADY_EXISTS", exception.getCode());
    }

    /*
     * 默认租户受保护，不能删除。
     */
    @Test
    void deleteTenant_shouldProtectDefaultTenant() {
        /* 准备租户相关依赖桩。 */
        TenantMapper tenantMapper = mock(TenantMapper.class);
        TenantUserRelMapper tenantUserRelMapper = mock(TenantUserRelMapper.class);
        AuditLogApplicationService auditLogApplicationService = mock(AuditLogApplicationService.class);

        /* 构造默认租户。 */
        TenantEntity defaultTenant = new TenantEntity();
        defaultTenant.setId(1L);
        defaultTenant.setTenantCode("default-tenant");
        when(tenantMapper.selectById(1L)).thenReturn(defaultTenant);

        /* 构造应用服务。 */
        TenantApplicationService service = new TenantApplicationService(
                tenantMapper,
                tenantUserRelMapper,
                auditLogApplicationService
        );

        /* 断言删除受保护。 */
        BusinessException exception = assertThrows(BusinessException.class, () -> service.deleteTenant(1L));
        assertEquals("TENANT_PROTECTED", exception.getCode());
    }
}
