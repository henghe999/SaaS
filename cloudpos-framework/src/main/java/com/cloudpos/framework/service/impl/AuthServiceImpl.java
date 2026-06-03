package com.cloudpos.framework.service.impl;

import com.cloudpos.common.exception.UnauthorizedException;
import com.cloudpos.framework.context.TenantContextHolder;
import com.cloudpos.framework.dto.auth.LoginRequest;
import com.cloudpos.framework.dto.auth.RefreshTokenRequest;
import com.cloudpos.framework.entity.UserEntity;
import com.cloudpos.framework.mapper.PermissionMapper;
import com.cloudpos.framework.mapper.UserMapper;
import com.cloudpos.framework.security.JwtTokenProvider;
import com.cloudpos.framework.security.LoginUser;
import com.cloudpos.framework.security.SecurityUserFactory;
import com.cloudpos.framework.security.SecurityUtils;
import com.cloudpos.framework.service.AuthService;
import com.cloudpos.framework.vo.auth.LoginResponse;
import com.cloudpos.framework.vo.auth.UserInfoResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PermissionMapper permissionMapper;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Override
    public LoginResponse login(LoginRequest request) {
        Long tenantId = request.getTenantId() != null ? request.getTenantId() : TenantContextHolder.getTenantId();
        UserEntity user = userMapper.findByUsernameAndTenant(request.getUsername(), tenantId);
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("invalid username or password");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new UnauthorizedException("account disabled");
        }
        List<String> authorities = permissionMapper.listPermissionCodesByUserId(user.getId());
        LoginUser loginUser = SecurityUserFactory.from(user, authorities);
        return buildResponse(loginUser);
    }

    @Override
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        Long userId = jwtTokenProvider.getUserId(request.getRefreshToken());
        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            throw new UnauthorizedException("user not found");
        }
        List<String> authorities = permissionMapper.listPermissionCodesByUserId(user.getId());
        return buildResponse(SecurityUserFactory.from(user, authorities));
    }

    @Override
    public void logout() {
    }

    @Override
    public UserInfoResponse currentUser() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        return UserInfoResponse.builder()
            .userId(loginUser.getUserId())
            .tenantId(loginUser.getTenantId())
            .username(loginUser.getUsername())
            .nickname(loginUser.getNickname())
            .authorities(loginUser.getAuthorityCodes())
            .build();
    }

    private LoginResponse buildResponse(LoginUser loginUser) {
        return LoginResponse.builder()
            .userId(loginUser.getUserId())
            .tenantId(loginUser.getTenantId())
            .username(loginUser.getUsername())
            .nickname(loginUser.getNickname())
            .authorities(loginUser.getAuthorityCodes())
            .accessToken(jwtTokenProvider.createAccessToken(loginUser))
            .refreshToken(jwtTokenProvider.createRefreshToken(loginUser))
            .build();
    }
}
