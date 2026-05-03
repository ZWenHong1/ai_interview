package org.example.ai_interview.common.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Map;

/*
 * 安全上下文工具类。
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static String currentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication == null ? "anonymous" : authentication.getName();
    }

    public static String currentRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getAuthorities().isEmpty()) {
            return "ANONYMOUS";
        }
        return authentication.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
    }

    /*
     * 获取当前租户 ID。
     *
     * @return 租户 ID，未登录或无租户信息时返回 null
     */
    public static Long currentTenantId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return null;
        }
        Object details = authentication.getDetails();
        if (details instanceof Map<?, ?> map) {
            Object tenantId = map.get("tenantId");
            if (tenantId instanceof Number number) {
                return number.longValue();
            }
        }
        return null;
    }

    /*
     * 判断当前用户是否为平台管理员。
     *
     * @return 是否为平台管理员
     */
    public static boolean isPlatformAdmin() {
        String role = currentRole();
        return "ADMIN".equals(role) || "SUPER_ADMIN".equals(role);
    }

    /*
     * 判断当前用户是否为租户管理员。
     *
     * @return 是否为租户管理员
     */
    public static boolean isTenantAdmin() {
        String role = currentRole();
        return "TENANT_ADMIN".equals(role) || isPlatformAdmin();
    }

    /*
     * 判断当前用户是否为候选人。
     *
     * @return 是否为候选人
     */
    public static boolean isCandidate() {
        return "CANDIDATE".equals(currentRole());
    }
}
