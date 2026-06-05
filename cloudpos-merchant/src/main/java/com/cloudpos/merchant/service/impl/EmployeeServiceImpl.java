package com.cloudpos.merchant.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.framework.context.TenantContextHolder;
import com.cloudpos.framework.entity.RoleEntity;
import com.cloudpos.framework.entity.UserEntity;
import com.cloudpos.framework.mapper.RoleMapper;
import com.cloudpos.framework.mapper.UserMapper;
import com.cloudpos.framework.mapper.UserRoleMapper;
import com.cloudpos.merchant.dto.EmployeeSaveRequest;
import com.cloudpos.merchant.entity.ShiftHandoverEntity;
import com.cloudpos.merchant.mapper.ShiftHandoverMapper;
import com.cloudpos.merchant.service.EmployeeService;
import com.cloudpos.merchant.vo.EmployeeListItemResponse;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private static final String CASHIER_ROLE_CODE = "cashier";
    private static final String CASHIER_ROLE_NAME = "收银员";

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final ShiftHandoverMapper shiftHandoverMapper;
    private final PasswordEncoder passwordEncoder;

    public EmployeeServiceImpl(UserMapper userMapper,
                               RoleMapper roleMapper,
                               UserRoleMapper userRoleMapper,
                               ShiftHandoverMapper shiftHandoverMapper,
                               PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.userRoleMapper = userRoleMapper;
        this.shiftHandoverMapper = shiftHandoverMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EmployeeListItemResponse create(EmployeeSaveRequest request) {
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
        bindCashierRole(user.getId(), tenantId);
        return toResponse(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EmployeeListItemResponse update(Long id, EmployeeSaveRequest request) {
        UserEntity user = loadCashierUser(id);
        validateUsernameUnique(request.getUsername(), currentTenantId(), id);
        user.setUsername(request.getUsername());
        user.setNickname(request.getNickname());
        user.setPhone(request.getPhone());
        if (StrUtil.isNotBlank(request.getPassword())) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        user.setStatus(request.getStatus());
        userMapper.updateById(user);
        bindCashierRole(user.getId(), currentTenantId());
        return toResponse(user);
    }

    @Override
    public EmployeeListItemResponse detail(Long id) {
        return toResponse(loadCashierUser(id));
    }

    @Override
    public List<EmployeeListItemResponse> list(String keyword, Integer status) {
        Long tenantId = currentTenantId();
        List<Long> cashierIds = userRoleMapper.listUserIdsByTenantAndRoleCode(tenantId, CASHIER_ROLE_CODE);
        if (cashierIds.isEmpty()) {
            return List.of();
        }
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<UserEntity>()
            .eq(UserEntity::getTenantId, tenantId)
            .in(UserEntity::getId, cashierIds);
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(query -> query.like(UserEntity::getUsername, keyword)
                .or()
                .like(UserEntity::getNickname, keyword)
                .or()
                .like(UserEntity::getPhone, keyword));
        }
        wrapper.eq(status != null, UserEntity::getStatus, status)
            .orderByDesc(UserEntity::getCreateTime);
        return userMapper.selectList(wrapper).stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<ShiftHandoverEntity> listRecentShifts(Long id) {
        UserEntity user = loadCashierUser(id);
        return shiftHandoverMapper.selectList(new LambdaQueryWrapper<ShiftHandoverEntity>()
            .eq(ShiftHandoverEntity::getTenantId, user.getTenantId())
            .eq(ShiftHandoverEntity::getCashierId, user.getId())
            .ge(ShiftHandoverEntity::getStartedAt, LocalDateTime.now().minusDays(7))
            .orderByDesc(ShiftHandoverEntity::getStartedAt));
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

    private UserEntity loadCashierUser(Long id) {
        UserEntity user = userMapper.selectById(id);
        if (user == null || !currentTenantId().equals(user.getTenantId())) {
            throw new BusinessException("employee not found");
        }
        String roleCode = userRoleMapper.getPrimaryRoleCodeByUserId(id);
        if (!CASHIER_ROLE_CODE.equals(roleCode)) {
            throw new BusinessException("employee not found");
        }
        return user;
    }

    private void bindCashierRole(Long userId, Long tenantId) {
        RoleEntity cashierRole = roleMapper.findByTenantAndRoleCode(tenantId, CASHIER_ROLE_CODE);
        if (cashierRole == null) {
            throw new BusinessException("cashier role not configured");
        }
        userRoleMapper.deleteByUserId(userId);
        userRoleMapper.insert(userId, cashierRole.getId());
    }

    private EmployeeListItemResponse toResponse(UserEntity user) {
        return EmployeeListItemResponse.builder()
            .id(user.getId())
            .tenantId(user.getTenantId())
            .username(user.getUsername())
            .nickname(user.getNickname())
            .phone(user.getPhone())
            .status(user.getStatus())
            .roleCode(CASHIER_ROLE_CODE)
            .roleName(CASHIER_ROLE_NAME)
            .createTime(user.getCreateTime())
            .build();
    }
}
