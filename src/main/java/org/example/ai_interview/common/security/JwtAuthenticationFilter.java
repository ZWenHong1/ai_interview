package org.example.ai_interview.common.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/*
 * JWT 认证过滤器。
 *
 * CTO 视角：
 * 统一处理 Bearer Token，保证认证逻辑不散落在各个 Controller 中。
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /* JWT 服务。 */
    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        /* 保存 JWT 服务依赖。 */
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        /* 读取 Authorization 头。 */
        String authorization = request.getHeader("Authorization");

        /* 无 Bearer Token 时直接放行。 */
        if (!StringUtils.hasText(authorization) || !authorization.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        /* 取出 Token 文本。 */
        String token = authorization.substring(7);

        try {
            /* 解析 token claims。 */
            Claims claims = jwtService.parseToken(token);
            String username = claims.getSubject();
            String role = String.valueOf(claims.get("role"));
            Long tenantId = claims.get("tenantId", Long.class);

            /* 写入 Spring Security 上下文。 */
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                    username,
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + role))
            );
            authenticationToken.setDetails(Map.of("tenantId", tenantId));
            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        } catch (Exception ignored) {
            /* Token 非法时不抛框架异常，交由后续权限链自然拒绝。 */
        }

        filterChain.doFilter(request, response);
    }
}
