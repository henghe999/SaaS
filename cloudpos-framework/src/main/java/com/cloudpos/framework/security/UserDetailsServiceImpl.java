package com.cloudpos.framework.security;

import com.cloudpos.common.exception.UnauthorizedException;
import com.cloudpos.framework.entity.UserEntity;
import com.cloudpos.framework.mapper.PermissionMapper;
import com.cloudpos.framework.mapper.UserMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserMapper userMapper;
    private final PermissionMapper permissionMapper;

    @Override
    public UserDetails loadUserByUsername(String username) {
        UserEntity user = userMapper.findByUsernameAndTenant(username, null);
        if (user == null) {
            throw new UnauthorizedException("invalid username or password");
        }
        List<String> authorities = permissionMapper.listPermissionCodesByUserId(user.getId());
        String roleCode = permissionMapper.getPrimaryRoleCodeByUserId(user.getId());
        return SecurityUserFactory.from(user, roleCode, authorities);
    }
}
