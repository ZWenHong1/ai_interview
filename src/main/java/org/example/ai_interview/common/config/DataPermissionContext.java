package org.example.ai_interview.common.config;

import org.example.ai_interview.common.annotation.DataPermission;

/*
 * 数据权限上下文。
 *
 * CTO 视角：
 * 使用 ThreadLocal 存储当前请求的数据权限级别，确保同一线程内的数据库操作都带数据权限过滤。
 */
public class DataPermissionContext {

    /* ThreadLocal 存储当前数据权限级别 */
    private static final ThreadLocal<DataPermission.DataScope> CURRENT_SCOPE = new ThreadLocal<>();

    /* ThreadLocal 存储当前用户 ID（用于 PERSONAL 级别） */
    private static final ThreadLocal<Long> CURRENT_USER_ID = new ThreadLocal<>();

    /* ThreadLocal 存储当前组织 ID（用于 ORGANIZATION 级别） */
    private static final ThreadLocal<Long> CURRENT_ORG_ID = new ThreadLocal<>();

    /* ThreadLocal 存储当前租户 ID（用于 TENANT 级别） */
    private static final ThreadLocal<Long> CURRENT_TENANT_ID = new ThreadLocal<>();

    /*
     * 设置当前数据权限级别。
     *
     * @param scope 数据权限级别
     */
    public static void setScope(DataPermission.DataScope scope) {
        CURRENT_SCOPE.set(scope);
    }

    /*
     * 获取当前数据权限级别。
     *
     * @return 数据权限级别
     */
    public static DataPermission.DataScope getScope() {
        return CURRENT_SCOPE.get();
    }

    /*
     * 设置当前用户 ID。
     *
     * @param userId 用户 ID
     */
    public static void setUserId(Long userId) {
        CURRENT_USER_ID.set(userId);
    }

    /*
     * 获取当前用户 ID。
     *
     * @return 用户 ID
     */
    public static Long getUserId() {
        return CURRENT_USER_ID.get();
    }

    /*
     * 设置当前组织 ID。
     *
     * @param orgId 组织 ID
     */
    public static void setOrgId(Long orgId) {
        CURRENT_ORG_ID.set(orgId);
    }

    /*
     * 获取当前组织 ID。
     *
     * @return 组织 ID
     */
    public static Long getOrgId() {
        return CURRENT_ORG_ID.get();
    }

    /*
     * 设置当前租户 ID。
     *
     * @param tenantId 租户 ID
     */
    public static void setTenantId(Long tenantId) {
        CURRENT_TENANT_ID.set(tenantId);
    }

    /*
     * 获取当前租户 ID。
     *
     * @return 租户 ID
     */
    public static Long getTenantId() {
        return CURRENT_TENANT_ID.get();
    }

    /*
     * 清除所有上下文数据。
     */
    public static void clear() {
        CURRENT_SCOPE.remove();
        CURRENT_USER_ID.remove();
        CURRENT_ORG_ID.remove();
        CURRENT_TENANT_ID.remove();
    }
}
