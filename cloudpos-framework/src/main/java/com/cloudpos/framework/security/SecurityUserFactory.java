package com.cloudpos.framework.security;

import com.cloudpos.framework.entity.UserEntity;
import java.util.List;

public final class SecurityUserFactory {

    private SecurityUserFactory() {
    }

    public static LoginUser from(UserEntity user, String roleCode, List<String> authorities) {
        return new LoginUser(
            user.getId(),
            user.getTenantId(),
            user.getUsername(),
            user.getPassword(),
            user.getNickname(),
            roleCode,
            user.getStatus(),
            authorities
        );
    }
}
