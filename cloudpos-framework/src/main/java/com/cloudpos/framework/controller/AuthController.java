package com.cloudpos.framework.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.framework.dto.auth.LoginRequest;
import com.cloudpos.framework.dto.auth.RefreshTokenRequest;
import com.cloudpos.framework.service.AuthService;
import com.cloudpos.framework.vo.auth.LoginResponse;
import com.cloudpos.framework.vo.auth.UserInfoResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Shared authentication API for the platform, merchant console, and POS console.
 */
@Api(tags = "认证")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Authenticates a user and returns access and refresh tokens.
     *
     * @param request login request with username, password, and optional tenant id
     * @return authenticated user context and tokens
     */
    @ApiOperation("登录并获取令牌")
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    /**
     * Exchanges a refresh token for a new access token pair.
     *
     * @param request refresh token request
     * @return refreshed user context and tokens
     */
    @ApiOperation("刷新访问令牌")
    @PostMapping("/refresh")
    public Result<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return Result.success(authService.refreshToken(request));
    }

    /**
     * Logs out the current user on the stateless API boundary.
     *
     * @return empty success result
     */
    @ApiOperation("退出登录")
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.success();
    }

    /**
     * Returns the authenticated user's current identity snapshot.
     *
     * @return current user identity, role, tenant, and authority list
     */
    @ApiOperation("获取当前登录用户")
    @GetMapping("/info")
    public Result<UserInfoResponse> info() {
        return Result.success(authService.currentUser());
    }
}
