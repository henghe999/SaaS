package com.cloudpos.framework.controller;

import com.cloudpos.common.result.Result;
import com.cloudpos.framework.dto.auth.LoginRequest;
import com.cloudpos.framework.dto.auth.RefreshTokenRequest;
import com.cloudpos.framework.service.AuthService;
import com.cloudpos.framework.vo.auth.LoginResponse;
import com.cloudpos.framework.vo.auth.UserInfoResponse;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @PostMapping("/refresh")
    public Result<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return Result.success(authService.refreshToken(request));
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return Result.success();
    }

    @GetMapping("/info")
    public Result<UserInfoResponse> info() {
        return Result.success(authService.currentUser());
    }
}
