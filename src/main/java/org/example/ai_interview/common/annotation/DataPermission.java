package org.example.ai_interview.common.annotation;

import java.lang.annotation.*;

/*
 * 数据权限注解。
 *
 * CTO 视角：
 * 支持四级数据权限控制：PERSONAL / ORGANIZATION / TENANT / GLOBAL。
 * 标注在 Service 方法上，由 DataPermissionInterceptor 拦截处理。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataPermission {

    /*
     * 数据权限级别。
     * PERSONAL: 只能访问自己的数据
     * ORGANIZATION: 只能访问本组织的数据
     * TENANT: 只能访问本租户的数据
     * GLOBAL: 可以访问所有数据（仅平台管理员）
     */
    DataScope scope() default DataScope.TENANT;

    /*
     * 数据权限级别枚举。
     */
    enum DataScope {
        PERSONAL,
        ORGANIZATION,
        TENANT,
        GLOBAL
    }
}
