package org.example.ai_interview.common.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.example.ai_interview.common.annotation.DataPermission;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.Map;

/*
 * 数据权限过滤器。
 *
 * CTO 视角：
 * 从请求头或 JWT 中提取用户、组织、租户信息，设置到 DataPermissionContext 中。
 */
@Component
@Order(2)
public class DataPermissionFilter implements Filter {

    /* 数据权限级别请求头 */
    private static final String DATA_SCOPE_HEADER = "X-Data-Scope";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        try {
            /* 从 JWT 中获取用户信息 */
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getDetails() instanceof Map<?, ?> details) {
                /* 设置用户 ID */
                Object userId = details.get("userId");
                if (userId instanceof Number number) {
                    DataPermissionContext.setUserId(number.longValue());
                }

                /* 设置组织 ID */
                Object orgId = details.get("organizationId");
                if (orgId instanceof Number number) {
                    DataPermissionContext.setOrgId(number.longValue());
                }

                /* 设置租户 ID */
                Object tenantId = details.get("tenantId");
                if (tenantId instanceof Number number) {
                    DataPermissionContext.setTenantId(number.longValue());
                }
            }

            /* 从请求头获取数据权限级别 */
            HttpServletRequest httpRequest = (HttpServletRequest) request;
            String scopeStr = httpRequest.getHeader(DATA_SCOPE_HEADER);
            if (StringUtils.hasText(scopeStr)) {
                try {
                    DataPermission.DataScope scope = DataPermission.DataScope.valueOf(scopeStr.toUpperCase());
                    DataPermissionContext.setScope(scope);
                } catch (IllegalArgumentException ignored) {
                    /* 无效的权限级别时使用默认值 TENANT */
                    DataPermissionContext.setScope(DataPermission.DataScope.TENANT);
                }
            } else {
                /* 默认使用 TENANT 级别 */
                DataPermissionContext.setScope(DataPermission.DataScope.TENANT);
            }

            chain.doFilter(request, response);
        } finally {
            /* 清除数据权限上下文，避免线程复用时污染 */
            DataPermissionContext.clear();
        }
    }
}
