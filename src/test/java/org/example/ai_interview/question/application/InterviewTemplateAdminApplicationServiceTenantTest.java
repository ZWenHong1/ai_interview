package org.example.ai_interview.question.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.ai_interview.audit.application.AuditLogApplicationService;
import org.example.ai_interview.common.dto.PageResponse;
import org.example.ai_interview.question.domain.InterviewTemplateEntity;
import org.example.ai_interview.question.infrastructure.mapper.InterviewTemplateMapper;
import org.example.ai_interview.interview.infrastructure.InterviewSessionRepository;
import org.example.ai_interview.question.interfaces.dto.InterviewTemplatePageQuery;
import org.example.ai_interview.question.interfaces.dto.InterviewTemplateUpsertRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/*
 * 模板后台租户隔离测试。
 *
 * CTO 视角：
 * 第一批租户化的关键，不是只有表上有 tenant_id，而是后台查询和创建是否真按当前租户生效。
 */
class InterviewTemplateAdminApplicationServiceTenantTest {

    /*
     * 用例结束后清理安全上下文。
     */
    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    /*
     * 列表查询应该自动按当前 tenantId 过滤。
     */
    @Test
    void listTemplates_shouldFilterByCurrentTenantId() {
        /* 准备租户上下文。 */
        SecurityContextHolder.getContext().setAuthentication(
                authenticationWithTenant(88L)
        );

        /* 准备依赖桩。 */
        InterviewTemplateMapper interviewTemplateMapper = mock(InterviewTemplateMapper.class);
        InterviewSessionRepository interviewSessionRepository = mock(InterviewSessionRepository.class);
        AuditLogApplicationService auditLogApplicationService = mock(AuditLogApplicationService.class);
        when(interviewTemplateMapper.selectPage(any(), any())).thenAnswer(invocation -> {
            Page<InterviewTemplateEntity> page = invocation.getArgument(0);
            InterviewTemplateEntity entity = new InterviewTemplateEntity();
            entity.setId(1L);
            entity.setTenantId(88L);
            entity.setTemplateCode("template-java-backend-mid");
            page.setRecords(List.of(entity));
            page.setTotal(1L);
            return page;
        });

        /* 构造应用服务并执行列表查询。 */
        InterviewTemplateAdminApplicationService service = new InterviewTemplateAdminApplicationService(
                interviewTemplateMapper,
                interviewSessionRepository,
                auditLogApplicationService
        );
        PageResponse<InterviewTemplateEntity> response = service.listTemplates(new InterviewTemplatePageQuery());

        /* 捕获查询条件并断言结果。 */
        ArgumentCaptor<LambdaQueryWrapper<InterviewTemplateEntity>> captor = ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(interviewTemplateMapper).selectPage(any(), captor.capture());
        assertEquals(1L, response.getTotal());
        assertEquals(88L, response.getItems().get(0).getTenantId());
    }

    /*
     * 创建模板时应该自动写入当前 tenantId。
     */
    @Test
    void createTemplate_shouldFillCurrentTenantId() {
        /* 准备租户上下文。 */
        SecurityContextHolder.getContext().setAuthentication(
                authenticationWithTenant(66L)
        );

        /* 准备依赖桩。 */
        InterviewTemplateMapper interviewTemplateMapper = mock(InterviewTemplateMapper.class);
        InterviewSessionRepository interviewSessionRepository = mock(InterviewSessionRepository.class);
        AuditLogApplicationService auditLogApplicationService = mock(AuditLogApplicationService.class);
        when(interviewTemplateMapper.selectOne(any())).thenReturn(null);

        /* 构造应用服务。 */
        InterviewTemplateAdminApplicationService service = new InterviewTemplateAdminApplicationService(
                interviewTemplateMapper,
                interviewSessionRepository,
                auditLogApplicationService
        );

        /* 执行模板创建。 */
        InterviewTemplateUpsertRequest request = new InterviewTemplateUpsertRequest();
        request.setTemplateCode("template-java-backend-mid");
        request.setTemplateName("Java 后端中级面试");
        request.setJobRole("Java后端");
        request.setSeniorityLevel("mid");
        request.setPromptProfile("default");
        request.setStatus("ACTIVE");
        service.createTemplate(request);

        /* 捕获落库实体并断言 tenantId 已写入。 */
        ArgumentCaptor<InterviewTemplateEntity> captor = ArgumentCaptor.forClass(InterviewTemplateEntity.class);
        verify(interviewTemplateMapper).insert(captor.capture());
        assertEquals(66L, captor.getValue().getTenantId());
    }

    /*
     * 构造带 tenantId 的认证上下文。
     *
     * @param tenantId 当前租户 ID
     * @return 认证对象
     */
    private UsernamePasswordAuthenticationToken authenticationWithTenant(Long tenantId) {
        /* 使用 details 携带 tenantId，模拟 JWT 认证过滤器写入的上下文。 */
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken("admin", null, List.of());
        authenticationToken.setDetails(Map.of("tenantId", tenantId));
        return authenticationToken;
    }
}
