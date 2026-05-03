package org.example.ai_interview.common.config;

/*
 * 租户上下文。
 *
 * CTO 视角：
 * 使用 ThreadLocal 存储当前请求的租户 ID，确保同一线程内的数据库操作都带租户过滤。
 */
public class TenantContext {

    private static final ThreadLocal<Long> CURRENT_TENANT_ID = new ThreadLocal<>();

    public static void setTenantId(Long tenantId) {
        CURRENT_TENANT_ID.set(tenantId);
    }

    public static Long getTenantId() {
        return CURRENT_TENANT_ID.get();
    }

    public static void clear() {
        CURRENT_TENANT_ID.remove();
    }
}
