package org.example.ai_interview.common.config;

import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.plugin.*;
import org.example.ai_interview.common.annotation.DataPermission;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.util.Properties;

/*
 * 数据权限 MyBatis 拦截器。
 *
 * CTO 视角：
 * 根据 DataPermissionContext 中的数据权限级别，自动为 SQL 添加数据过滤条件。
 * 支持 PERSONAL / ORGANIZATION / TENANT / GLOBAL 四级权限控制。
 */
@Component
@Intercepts({
        @Signature(type = StatementHandler.class, method = "prepare", args = {Connection.class, Integer.class})
})
public class DataPermissionInterceptor implements Interceptor {

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        /* 获取当前数据权限级别 */
        DataPermission.DataScope scope = DataPermissionContext.getScope();

        /* 没有设置数据权限时直接放行 */
        if (scope == null) {
            return invocation.proceed();
        }

        /* GLOBAL 级别不需要添加过滤条件 */
        if (scope == DataPermission.DataScope.GLOBAL) {
            return invocation.proceed();
        }

        /* 获取当前 SQL */
        StatementHandler handler = (StatementHandler) invocation.getTarget();
        BoundSql boundSql = handler.getBoundSql();
        String originalSql = boundSql.getSql();

        /* 根据权限级别添加过滤条件 */
        String newSql = addDataFilter(originalSql, scope);

        /* 替换 SQL */
        Field sqlField = BoundSql.class.getDeclaredField("sql");
        sqlField.setAccessible(true);
        sqlField.set(boundSql, newSql);

        return invocation.proceed();
    }

    /*
     * 根据权限级别添加数据过滤条件。
     *
     * @param sql 原始 SQL
     * @param scope 数据权限级别
     * @return 添加过滤条件后的 SQL
     */
    private String addDataFilter(String sql, DataPermission.DataScope scope) {
        String lowerSql = sql.toLowerCase();

        switch (scope) {
            case PERSONAL -> {
                /* PERSONAL 级别：只允许访问自己创建的数据 */
                Long userId = DataPermissionContext.getUserId();
                if (userId != null && !lowerSql.contains("created_by")) {
                    return addWhereOrAnd(sql) + " created_by = " + userId;
                }
            }
            case ORGANIZATION -> {
                /* ORGANIZATION 级别：只允许访问本组织的数据 */
                Long orgId = DataPermissionContext.getOrgId();
                if (orgId != null && !lowerSql.contains("organization_id")) {
                    return addWhereOrAnd(sql) + " organization_id = " + orgId;
                }
            }
            case TENANT -> {
                /* TENANT 级别：只允许访问本租户的数据 */
                Long tenantId = DataPermissionContext.getTenantId();
                if (tenantId != null && !lowerSql.contains("tenant_id")) {
                    return addWhereOrAnd(sql) + " tenant_id = " + tenantId;
                }
            }
            default -> {
                /* GLOBAL 级别：不需要过滤 */
            }
        }

        return sql;
    }

    /*
     * 判断 SQL 是否已有 WHERE 子句，返回适当的连接符。
     *
     * @param sql 原始 SQL
     * @return WHERE 或 AND
     */
    private String addWhereOrAnd(String sql) {
        String lowerSql = sql.toLowerCase();
        if (lowerSql.contains("where")) {
            return " AND ";
        }
        return " WHERE ";
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
    }
}
