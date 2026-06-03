package com.cloudpos.merchant.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.framework.context.TenantContextHolder;
import com.cloudpos.framework.entity.UserEntity;
import com.cloudpos.framework.mapper.UserMapper;
import com.cloudpos.merchant.dto.EmployeeSaveRequest;
import com.cloudpos.merchant.service.EmployeeService;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public EmployeeServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserEntity create(EmployeeSaveRequest request) {
        Long tenantId = currentTenantId();
        validateUsernameUnique(request.getUsername(), tenantId, null);
        UserEntity user = new UserEntity();
        user.setTenantId(tenantId);
        user.setUsername(request.getUsername());
        user.setNickname(request.getNickname());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(StrUtil.blankToDefault(request.getPassword(), "Admin@123456")));
        user.setStatus(request.getStatus());
        userMapper.insert(user);
        return user;
    }

    @Override
    public UserEntity update(Long id, EmployeeSaveRequest request) {
        UserEntity user = detail(id);
        validateUsernameUnique(request.getUsername(), currentTenantId(), id);
        user.setUsername(request.getUsername());
        user.setNickname(request.getNickname());
        user.setPhone(request.getPhone());
        if (StrUtil.isNotBlank(request.getPassword())) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        user.setStatus(request.getStatus());
        userMapper.updateById(user);
        return user;
    }

    @Override
    public UserEntity detail(Long id) {
        UserEntity user = userMapper.selectById(id);
        if (user == null || !currentTenantId().equals(user.getTenantId())) {
            throw new BusinessException("employee not found");
        }
        return user;
    }

    @Override
    public List<UserEntity> list(String keyword, Integer status) {
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(query -> query.like(UserEntity::getUsername, keyword)
                .or()
                .like(UserEntity::getNickname, keyword)
                .or()
                .like(UserEntity::getPhone, keyword));
        }
        wrapper.eq(status != null, UserEntity::getStatus, status)
            .orderByDesc(UserEntity::getCreateTime);
        return userMapper.selectList(wrapper);
    }

    private void validateUsernameUnique(String username, Long tenantId, Long excludeId) {
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<UserEntity>()
            .eq(UserEntity::getTenantId, tenantId)
            .eq(UserEntity::getUsername, username)
            .ne(excludeId != null, UserEntity::getId, excludeId);
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("username already exists");
        }
    }

    private Long currentTenantId() {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("missing tenant context");
        }
        return tenantId;
    }
}
