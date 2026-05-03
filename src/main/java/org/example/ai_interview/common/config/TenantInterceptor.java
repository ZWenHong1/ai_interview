package org.example.ai_interview.common.config;

import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.plugin.*;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.util.Properties;

/*
 * MyBatis 多租户拦截器。
 *
 * CTO 视角：
 * 自动为 SQL 查询添加租户过滤条件，实现数据隔离。
 * 支持配置忽略表和租户字段名。
 */
@Component
@Intercepts({
        @Signature(type = StatementHandler.class, method = "prepare", args = {Connection.class, Integer.class})
})
public class TenantInterceptor implements Interceptor {

    private final MultiTenantProperties properties;

    public TenantInterceptor(MultiTenantProperties properties) {
        this.properties = properties;
    }

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        if (!properties.isEnabled()) {
            return invocation.proceed();
        }

        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            return invocation.proceed();
        }

        StatementHandler handler = (StatementHandler) invocation.getTarget();
        BoundSql boundSql = handler.getBoundSql();
        String originalSql = boundSql.getSql();

        if (isIgnoreTable(originalSql)) {
            return invocation.proceed();
        }

        String tenantColumn = properties.getTenantColumn();
        String newSql = addTenantCondition(originalSql, tenantColumn, tenantId);

        Field sqlField = BoundSql.class.getDeclaredField("sql");
        sqlField.setAccessible(true);
        sqlField.set(boundSql, newSql);

        return invocation.proceed();
    }

    private boolean isIgnoreTable(String sql) {
        String lowerSql = sql.toLowerCase();
        for (String table : properties.getIgnoreTables()) {
            if (lowerSql.contains(table.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private String addTenantCondition(String sql, String tenantColumn, Long tenantId) {
        String lowerSql = sql.toLowerCase();

        if (lowerSql.contains("where")) {
            return sql + " AND " + tenantColumn + " = " + tenantId;
        } else {
            return sql + " WHERE " + tenantColumn + " = " + tenantId;
        }
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
    }
}
