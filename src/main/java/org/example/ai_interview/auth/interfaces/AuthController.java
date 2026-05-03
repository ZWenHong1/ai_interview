package org.example.ai_interview.auth.interfaces;

import jakarta.validation.Valid;
import org.example.ai_interview.auth.application.AuthApplicationService;
import org.example.ai_interview.auth.domain.UserEntity;
import org.example.ai_interview.auth.interfaces.dto.AuthTokenResponse;
import org.example.ai_interview.auth.interfaces.dto.LoginRequest;
import org.example.ai_interview.auth.interfaces.dto.RegisterRequest;
import org.example.ai_interview.common.api.ApiResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/*
 * 认证接口。
 */
@RestController
public class AuthController {

    private final AuthApplicationService authApplicationService;

    public AuthController(AuthApplicationService authApplicationService) {
        /* 保存认证应用服务依赖。 */
        this.authApplicationService = authApplicationService;
    }

    @PostMapping("/api/v1/auth/register")
    public ApiResponse<AuthTokenResponse> register(@Valid @RequestBody RegisterRequest request) {
        /* 调用注册用例。 */
        return ApiResponse.success(authApplicationService.register(request));
    }

    @PostMapping("/api/v1/auth/login")
    public ApiResponse<AuthTokenResponse> login(@Valid @RequestBody LoginRequest request) {
        /* 调用登录用例。 */
        return ApiResponse.success(authApplicationService.login(request));
    }

    @GetMapping("/api/v1/auth/me")
    public ApiResponse<Map<String, Object>> me(Authentication authentication) {
        /* 未登录时返回匿名态。 */
        if (authentication == null) {
            return ApiResponse.success(Map.of("authenticated", false));
        }

        /* 读取当前登录用户。 */
        UserEntity user = authApplicationService.findByUsername(authentication.getName());
        if (user == null) {
            return ApiResponse.success(Map.of("authenticated", false));
        }

        /* 返回当前用户信息。 */
        return ApiResponse.success(Map.of(
                "authenticated", true,
                "username", user.getUsername(),
                "displayName", user.getDisplayName(),
                "role", user.getRole(),
                "tenantId", user.getTenantId(),
                "authorities", authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList()
        ));
    }
}
