package org.example.ai_interview.common.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ai_interview.auth.domain.UserEntity;
import org.example.ai_interview.auth.infrastructure.mapper.UserMapper;
import org.example.ai_interview.rbac.domain.PermissionEntity;
import org.example.ai_interview.rbac.domain.RoleEntity;
import org.example.ai_interview.rbac.domain.RolePermissionRelEntity;
import org.example.ai_interview.rbac.domain.UserRoleRelEntity;
import org.example.ai_interview.rbac.infrastructure.mapper.PermissionMapper;
import org.example.ai_interview.rbac.infrastructure.mapper.RoleMapper;
import org.example.ai_interview.rbac.infrastructure.mapper.RolePermissionRelMapper;
import org.example.ai_interview.rbac.infrastructure.mapper.UserRoleRelMapper;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.ArrayList;
import java.util.List;

/*
 * Spring Security 配置。
 *
 * CTO 视角：
 * 先把认证鉴权框架搭好，再逐步把后台能力挂到受保护的路由下。
 */
@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfiguration {

    /*
     * 注册密码编码器。
     *
     * @return PasswordEncoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        /* 使用 Spring 推荐的委派编码器，兼容 {bcrypt}/{noop} 等前缀。 */
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    /*
     * 注册数据库版 UserDetailsService。
     *
     * @param userMapper 用户 Mapper
     * @return UserDetailsService
     */
    @Bean
    public UserDetailsService userDetailsService(
            UserMapper userMapper,
            RoleMapper roleMapper,
            UserRoleRelMapper userRoleRelMapper,
            PermissionMapper permissionMapper,
            RolePermissionRelMapper rolePermissionRelMapper
    ) {
        /* 从数据库读取真实用户，而不是使用默认内存用户。 */
        return username -> {
            UserEntity user = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>()
                    .eq(UserEntity::getUsername, username));
            if (user == null) {
                throw new UsernameNotFoundException("用户不存在: " + username);
            }

            List<SimpleGrantedAuthority> authorities = new ArrayList<>();
            List<UserRoleRelEntity> userRoleRels = userRoleRelMapper.selectList(new LambdaQueryWrapper<UserRoleRelEntity>()
                    .eq(UserRoleRelEntity::getUserId, user.getId()));

            for (UserRoleRelEntity userRoleRel : userRoleRels) {
                RoleEntity role = roleMapper.selectById(userRoleRel.getRoleId());
                if (role != null) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getRoleCode()));
                    List<RolePermissionRelEntity> rolePermissionRels = rolePermissionRelMapper.selectList(
                            new LambdaQueryWrapper<RolePermissionRelEntity>().eq(RolePermissionRelEntity::getRoleId, role.getId())
                    );
                    for (RolePermissionRelEntity rolePermissionRel : rolePermissionRels) {
                        PermissionEntity permission = permissionMapper.selectById(rolePermissionRel.getPermissionId());
                        if (permission != null) {
                            authorities.add(new SimpleGrantedAuthority(permission.getPermissionCode()));
                        }
                    }
                }
            }

            if (authorities.isEmpty()) {
                authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole()));
            }

            return new User(
                    user.getUsername(),
                    user.getPasswordHash(),
                    authorities
            );
        };
    }

    /*
     * 注册安全过滤链。
     *
     * @param http HttpSecurity
     * @param jwtAuthenticationFilter JWT 过滤器
     * @return SecurityFilterChain
     * @throws Exception 安全配置异常
     */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter
    ) throws Exception {
        /* 关闭 CSRF，当前项目主要作为前后端分离 REST API。 */
        http.csrf(csrf -> csrf.disable());

        /* 设置无状态会话，全部走 JWT。 */
        http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        /* 配置接口放行与后台路由权限。 */
        http.authorizeHttpRequests(authorize -> authorize
                .requestMatchers(
                        "/api-docs/**",
                        "/swagger-ui.html",
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/actuator/health",
                        "/actuator/info",
                        "/api/v1/auth/**",
                        "/api/v1/interview-templates",
                        "/api/v1/ai/llm-providers",
                        "/api/v1/speech/tts-voices",
                        "/api/v1/interview-sessions/**",
                        "/api/v1/candidates/**"
                ).permitAll()
                .requestMatchers("/api/v1/admin/question-banks/**")
                .hasAuthority("admin:question:manage")
                .requestMatchers("/api/v1/admin/interview-templates/**")
                .hasAuthority("admin:template:manage")
                .requestMatchers("/api/v1/admin/prompt-configs/**")
                .hasAuthority("admin:prompt:manage")
                .requestMatchers("/api/v1/admin/llm-provider-configs/**")
                .hasAuthority("admin:provider:manage")
                .requestMatchers("/api/v1/admin/menus/**", "/api/v1/admin/routes/**")
                .hasAuthority("admin:menu:manage")
                .requestMatchers("/api/v1/admin/tenants/**")
                .hasAuthority("admin:tenant:manage")
                .requestMatchers("/api/v1/admin/users/**", "/api/v1/admin/roles/**", "/api/v1/admin/permissions/**")
                .hasAuthority("admin:user:manage")
                .requestMatchers("/api/v1/enterprise/organizations/**")
                .hasAuthority("admin:organization:manage")
                .requestMatchers("/api/v1/admin/knowledge/**")
                .hasAuthority("admin:knowledge:manage")
                .requestMatchers("/api/v1/audit/**")
                .hasAuthority("admin:audit:view")
                .requestMatchers("/api/v1/analytics/**")
                .hasAuthority("admin:analytics:view")
                .anyRequest().authenticated()
        );

        /* 注册 JWT 过滤器。 */
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        /* 使用默认基础配置。 */
        http.httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
