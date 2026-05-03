package org.example.ai_interview.common.config;

import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.lang.reflect.Field;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TenantInterceptorTest {

    @Mock
    private MultiTenantProperties properties;

    @Mock
    private StatementHandler statementHandler;

    @Mock
    private Connection connection;

    @InjectMocks
    private TenantInterceptor tenantInterceptor;

    private BoundSql boundSql;

    @BeforeEach
    void setUp() throws Exception {
        boundSql = createBoundSql("SELECT 1");
        when(statementHandler.getBoundSql()).thenReturn(boundSql);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    private BoundSql createBoundSql(String sql) throws Exception {
        BoundSql testBoundSql = mock(BoundSql.class);
        when(testBoundSql.getSql()).thenReturn(sql);

        Field sqlField = BoundSql.class.getDeclaredField("sql");
        sqlField.setAccessible(true);
        sqlField.set(testBoundSql, sql);

        return testBoundSql;
    }

    @Test
    void intercept_Disabled() throws Throwable {
        when(properties.isEnabled()).thenReturn(false);

        org.apache.ibatis.plugin.Invocation invocation = mock(org.apache.ibatis.plugin.Invocation.class);
        when(invocation.getTarget()).thenReturn(statementHandler);
        when(invocation.proceed()).thenReturn(null);

        Object result = tenantInterceptor.intercept(invocation);

        assertNull(result);
        verify(invocation).proceed();
    }

    @Test
    void intercept_NoTenantId() throws Throwable {
        when(properties.isEnabled()).thenReturn(true);
        TenantContext.clear();

        org.apache.ibatis.plugin.Invocation invocation = mock(org.apache.ibatis.plugin.Invocation.class);
        when(invocation.getTarget()).thenReturn(statementHandler);
        when(invocation.proceed()).thenReturn(null);

        Object result = tenantInterceptor.intercept(invocation);

        assertNull(result);
        verify(invocation).proceed();
    }

    @Test
    void intercept_WithTenantId() throws Throwable {
        when(properties.isEnabled()).thenReturn(true);
        when(properties.getTenantColumn()).thenReturn("organization_id");
        when(properties.getIgnoreTables()).thenReturn(java.util.List.of());

        TenantContext.setTenantId(1L);

        boundSql = createBoundSql("SELECT * FROM users WHERE id = 1");
        when(statementHandler.getBoundSql()).thenReturn(boundSql);

        org.apache.ibatis.plugin.Invocation invocation = mock(org.apache.ibatis.plugin.Invocation.class);
        when(invocation.getTarget()).thenReturn(statementHandler);
        when(invocation.proceed()).thenReturn(null);

        Object result = tenantInterceptor.intercept(invocation);

        assertNull(result);

        Field sqlField = BoundSql.class.getDeclaredField("sql");
        sqlField.setAccessible(true);
        String modifiedSql = (String) sqlField.get(boundSql);
        assertNotNull(modifiedSql);
        assertTrue(modifiedSql.contains("organization_id = 1"));
    }

    @Test
    void intercept_IgnoreTable() throws Throwable {
        when(properties.isEnabled()).thenReturn(true);
        when(properties.getIgnoreTables()).thenReturn(java.util.List.of("audit_logs"));

        TenantContext.setTenantId(1L);

        String originalSql = "SELECT * FROM audit_logs WHERE id = 1";
        boundSql = createBoundSql(originalSql);
        when(statementHandler.getBoundSql()).thenReturn(boundSql);

        org.apache.ibatis.plugin.Invocation invocation = mock(org.apache.ibatis.plugin.Invocation.class);
        when(invocation.getTarget()).thenReturn(statementHandler);
        when(invocation.proceed()).thenReturn(null);

        Object result = tenantInterceptor.intercept(invocation);

        assertNull(result);

        Field sqlField = BoundSql.class.getDeclaredField("sql");
        sqlField.setAccessible(true);
        String finalSql = (String) sqlField.get(boundSql);
        assertEquals(originalSql, finalSql);
    }
}
