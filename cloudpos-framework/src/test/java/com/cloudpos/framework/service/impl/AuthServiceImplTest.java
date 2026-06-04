package com.cloudpos.framework.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.cloudpos.common.exception.ForbiddenException;
import com.cloudpos.common.exception.UnauthorizedException;
import com.cloudpos.framework.dto.auth.LoginRequest;
import com.cloudpos.framework.entity.UserEntity;
import com.cloudpos.framework.mapper.PermissionMapper;
import com.cloudpos.framework.mapper.UserMapper;
import com.cloudpos.framework.security.JwtTokenProvider;
import com.cloudpos.framework.service.TenantPackageFeatureService;
import com.cloudpos.framework.tenant.TenantPackageFeatureSnapshot;
import com.cloudpos.framework.vo.auth.LoginResponse;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PermissionMapper permissionMapper;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private TenantPackageFeatureService tenantPackageFeatureService;

    @InjectMocks
    private AuthServiceImpl authService;

    private LoginRequest loginRequest;
    private UserEntity userEntity;

    @BeforeEach
    void setUp() {
        loginRequest = new LoginRequest();
        loginRequest.setTenantId(1L);
        loginRequest.setUsername("merchant_admin");
        loginRequest.setPassword("Admin@123456");

        userEntity = new UserEntity();
        userEntity.setId(2L);
        userEntity.setTenantId(1L);
        userEntity.setUsername("merchant_admin");
        userEntity.setPassword("{noop}Admin@123456");
        userEntity.setNickname("商户管理员");
        userEntity.setStatus(1);
    }

    @Test
    void shouldLoginSuccessfully() {
        when(userMapper.findByUsernameAndTenant("merchant_admin", 1L)).thenReturn(userEntity);
        when(passwordEncoder.matches("Admin@123456", "{noop}Admin@123456")).thenReturn(true);
        when(permissionMapper.listPermissionCodesByUserId(2L)).thenReturn(List.of("product:view", "order:create"));
        when(permissionMapper.getPrimaryRoleCodeByUserId(2L)).thenReturn("merchant_admin");
        when(tenantPackageFeatureService.getCurrentSnapshot(1L)).thenReturn(createPackageSnapshot());
        when(tenantPackageFeatureService.getCurrentFeatureCodes(1L)).thenReturn(List.of("product_management"));
        when(jwtTokenProvider.createAccessToken(org.mockito.ArgumentMatchers.any())).thenReturn("access-token");
        when(jwtTokenProvider.createRefreshToken(org.mockito.ArgumentMatchers.any())).thenReturn("refresh-token");

        LoginResponse response = authService.login(loginRequest);

        assertEquals(2L, response.getUserId());
        assertEquals(1L, response.getTenantId());
        assertEquals("merchant_admin", response.getUsername());
        assertEquals("merchant_admin", response.getRoleCode());
        assertEquals("access-token", response.getAccessToken());
        assertNotNull(response.getAuthorities());
    }

    @Test
    void shouldRejectInvalidPassword() {
        when(userMapper.findByUsernameAndTenant(anyString(), org.mockito.ArgumentMatchers.eq(1L))).thenReturn(userEntity);
        when(passwordEncoder.matches("Admin@123456", "{noop}Admin@123456")).thenReturn(false);

        assertThrows(UnauthorizedException.class, () -> authService.login(loginRequest));
    }

    @Test
    void shouldRejectUnavailableTenantPackage() {
        when(userMapper.findByUsernameAndTenant("merchant_admin", 1L)).thenReturn(userEntity);
        when(passwordEncoder.matches("Admin@123456", "{noop}Admin@123456")).thenReturn(true);
        when(permissionMapper.listPermissionCodesByUserId(2L)).thenReturn(List.of("product:view"));
        when(permissionMapper.getPrimaryRoleCodeByUserId(2L)).thenReturn("merchant_admin");
        when(tenantPackageFeatureService.getCurrentSnapshot(1L)).thenReturn(null);

        assertThrows(ForbiddenException.class, () -> authService.login(loginRequest));
    }

    private TenantPackageFeatureSnapshot createPackageSnapshot() {
        TenantPackageFeatureSnapshot snapshot = new TenantPackageFeatureSnapshot();
        snapshot.setTenantId(1L);
        snapshot.setPackageName("基础版");
        snapshot.setPackageCode("basic");
        snapshot.setFeatureCodes("product_management");
        snapshot.setFeatureSummary("商品中心");
        return snapshot;
    }
}
