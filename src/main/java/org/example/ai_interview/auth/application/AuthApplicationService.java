package org.example.ai_interview.auth.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ai_interview.auth.domain.UserEntity;
import org.example.ai_interview.auth.infrastructure.mapper.UserMapper;
import org.example.ai_interview.auth.interfaces.dto.AuthTokenResponse;
import org.example.ai_interview.auth.interfaces.dto.LoginRequest;
import org.example.ai_interview.auth.interfaces.dto.RegisterRequest;
import org.example.ai_interview.common.error.BusinessException;
import org.example.ai_interview.common.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

/*
 * 认证应用服务。
 *
 * CTO 视角：
 * 登录和注册流程是企业化基础能力，必须和业务用例解耦，不写在 Controller 中。
 */
@Service
public class AuthApplicationService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthApplicationService(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtService jwtService) {
        /* 保存用户 Mapper。 */
        this.userMapper = userMapper;
        /* 保存密码编码器。 */
        this.passwordEncoder = passwordEncoder;
        /* 保存 JWT 服务。 */
        this.jwtService = jwtService;
    }

    public AuthTokenResponse register(RegisterRequest request) {
        /* 校验用户名是否已存在。 */
        if (findByUsername(request.getUsername()) != null) {
            throw new BusinessException("USER_ALREADY_EXISTS", "用户名已存在", HttpStatus.CONFLICT);
        }

        /* 构造新用户实体。 */
        UserEntity user = new UserEntity();
        user.setExternalId("user-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        user.setUsername(request.getUsername());
        user.setDisplayName(request.getDisplayName());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole("CANDIDATE");
        user.setStatus("ACTIVE");

        /* 写入数据库。 */
        userMapper.insert(user);

        /* 返回登录结果。 */
        return buildTokenResponse(user);
    }

    public AuthTokenResponse login(LoginRequest request) {
        /* 查询用户。 */
        UserEntity user = findByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException("USER_NOT_FOUND", "用户不存在", HttpStatus.NOT_FOUND);
        }

        /* 校验密码。 */
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException("BAD_CREDENTIALS", "用户名或密码错误", HttpStatus.UNAUTHORIZED);
        }

        return buildTokenResponse(user);
    }

    public UserEntity findByUsername(String username) {
        /* 按用户名查询用户。 */
        return userMapper.selectOne(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getUsername, username));
    }

    private AuthTokenResponse buildTokenResponse(UserEntity user) {
        /* 构造认证结果。 */
        AuthTokenResponse response = new AuthTokenResponse();
        response.setAccessToken(jwtService.generateAccessToken(user.getUsername(), user.getRole(), user.getTenantId()));
        response.setTokenType("Bearer");
        response.setUsername(user.getUsername());
        response.setDisplayName(user.getDisplayName());
        response.setRole(user.getRole());
        response.setTenantId(user.getTenantId());
        return response;
    }
}
