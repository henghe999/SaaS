package com.cloudpos.framework.service;

import com.cloudpos.framework.dto.auth.LoginRequest;
import com.cloudpos.framework.dto.auth.RefreshTokenRequest;
import com.cloudpos.framework.vo.auth.LoginResponse;
import com.cloudpos.framework.vo.auth.UserInfoResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    LoginResponse refreshToken(RefreshTokenRequest request);

    void logout();

    UserInfoResponse currentUser();
}
