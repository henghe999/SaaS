package com.cloudpos.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.framework.entity.RoleEntity;
import com.cloudpos.framework.entity.UserEntity;
import com.cloudpos.framework.mapper.PermissionMapper;
import com.cloudpos.framework.mapper.RoleMapper;
import com.cloudpos.framework.mapper.UserMapper;
import com.cloudpos.framework.mapper.UserRoleMapper;
import com.cloudpos.framework.security.SecurityUtils;
import com.cloudpos.platform.dto.TenantAuditRequest;
import com.cloudpos.platform.dto.TenantRegisterRequest;
import com.cloudpos.platform.dto.TenantSaveRequest;
import com.cloudpos.platform.entity.PackageDefinitionEntity;
import com.cloudpos.platform.entity.SystemConfigEntity;
import com.cloudpos.platform.entity.TenantEntity;
import com.cloudpos.platform.entity.TenantSubscriptionEntity;
import com.cloudpos.platform.mapper.PackageDefinitionMapper;
import com.cloudpos.platform.mapper.SystemConfigMapper;
import com.cloudpos.platform.mapper.TenantCleanupMapper;
import com.cloudpos.platform.mapper.TenantMapper;
import com.cloudpos.platform.mapper.TenantSubscriptionMapper;
import com.cloudpos.platform.service.TenantService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TenantServiceImpl extends ServiceImpl<TenantMapper, TenantEntity> implements TenantService {

    private static final int TENANT_STATUS_ACTIVE = 1;
    private static final int TENANT_STATUS_PENDING = 0;
    private static final int TENANT_STATUS_FROZEN = 2;
    private static final int SUBSCRIPTION_STATUS_ACTIVE = 1;
    private static final int SUBSCRIPTION_STATUS_DISABLED = 0;
    private static final int DEFAULT_TRIAL_DAYS = 30;
    private static final String CONFIG_REGISTER_ENABLED = "register.enabled";
    private static final String CONFIG_REGISTER_DEFAULT_PACKAGE = "register.defaultPackageCode";
    private static final String CONFIG_TRIAL_DAYS = "trial.days";
    private static final String DEFAULT_PACKAGE_CODE = "basic";
    private static final String DEFAULT_ADMIN_USERNAME = "merchant_admin";
    private static final String DEFAULT_ADMIN_PASSWORD = "Admin@123456";
    private static final List<String> MERCHANT_ADMIN_PERMISSION_CODES = List.of(
        "product:view", "product:add", "product:edit", "product:delete", "product:import",
        "category:view", "category:add", "category:edit", "category:delete",
        "order:view", "order:create", "order:refund", "order:export",
        "member:view", "member:add", "member:edit", "member:recharge",
        "coupon:view", "coupon:add", "coupon:edit", "coupon:issue",
        "promotion:view", "promotion:add", "promotion:edit",
        "report:view",
        "employee:view", "employee:add", "employee:edit",
        "store:setting"
    );
    private static final List<String> CASHIER_PERMISSION_CODES = List.of(
        "product:view",
        "category:view",
        "order:create",
        "member:view",
        "coupon:view",
        "pos:shift"
    );

    private final PackageDefinitionMapper packageDefinitionMapper;
    private final SystemConfigMapper systemConfigMapper;
    private final TenantSubscriptionMapper tenantSubscriptionMapper;
    private final TenantCleanupMapper tenantCleanupMapper;
    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;
    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;

    public TenantServiceImpl(PackageDefinitionMapper packageDefinitionMapper,
                             SystemConfigMapper systemConfigMapper,
                             TenantSubscriptionMapper tenantSubscriptionMapper,
                             TenantCleanupMapper tenantCleanupMapper,
                             RoleMapper roleMapper,
                             PermissionMapper permissionMapper,
                             UserMapper userMapper,
                             UserRoleMapper userRoleMapper,
                             PasswordEncoder passwordEncoder) {
        this.packageDefinitionMapper = packageDefinitionMapper;
        this.systemConfigMapper = systemConfigMapper;
        this.tenantSubscriptionMapper = tenantSubscriptionMapper;
        this.tenantCleanupMapper = tenantCleanupMapper;
        this.roleMapper = roleMapper;
        this.permissionMapper = permissionMapper;
        this.userMapper = userMapper;
        this.userRoleMapper = userRoleMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TenantEntity create(TenantSaveRequest request) {
        PackageDefinitionEntity packageDefinition = loadEnabledPackageDefinition(request.getPackageDefinitionId());
        return createTenantWithSetup(request, packageDefinition);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TenantEntity register(TenantRegisterRequest request) {
        if (!isConfigEnabled(CONFIG_REGISTER_ENABLED, true)) {
            throw new BusinessException("merchant registration is disabled");
        }
        TenantSaveRequest saveRequest = new TenantSaveRequest();
        saveRequest.setTenantName(request.getTenantName());
        saveRequest.setContactName(request.getContactName());
        saveRequest.setContactPhone(request.getContactPhone());
        saveRequest.setAddress(request.getAddress());
        saveRequest.setStatus(TENANT_STATUS_PENDING);
        saveRequest.setExpireTime(LocalDateTime.now().plusDays(resolveTrialDays()));
        saveRequest.setAuditRemark("商户自助注册申请");
        saveRequest.setAdminUsername(request.getAdminUsername());
        saveRequest.setAdminPassword(request.getAdminPassword());
        PackageDefinitionEntity packageDefinition = loadRegistrationPackageDefinition();
        saveRequest.setPackageDefinitionId(packageDefinition.getId());
        return createTenantWithSetup(saveRequest, packageDefinition);
    }

    private TenantEntity createTenantWithSetup(TenantSaveRequest request, PackageDefinitionEntity packageDefinition) {
        TenantEntity tenant = new TenantEntity();
        copy(request, tenant);
        save(tenant);
        createSubscription(tenant, packageDefinition);
        RoleEntity merchantAdminRole = createRole(tenant.getId(), "商户管理员", "merchant_admin", MERCHANT_ADMIN_PERMISSION_CODES);
        createRole(tenant.getId(), "收银员", "cashier", CASHIER_PERMISSION_CODES);
        createMerchantAdminUser(tenant, merchantAdminRole, request);
        return tenant;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TenantEntity update(Long id, TenantSaveRequest request) {
        TenantEntity tenant = getById(id);
        if (tenant == null) {
            throw new BusinessException("tenant not found");
        }
        copy(request, tenant);
        updateById(tenant);
        return tenant;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TenantEntity audit(Long id, TenantAuditRequest request, Long auditorId) {
        TenantEntity tenant = getById(id);
        if (tenant == null) {
            throw new BusinessException("tenant not found");
        }
        tenant.setStatus(request.getStatus());
        tenant.setAuditRemark(request.getAuditRemark());
        tenant.setAuditTime(LocalDateTime.now());
        tenant.setAuditorId(auditorId);
        updateById(tenant);
        syncSubscriptionStatus(id, request.getStatus());
        syncTenantRoleStatus(id, request.getStatus());
        syncTenantUserStatus(id, request.getStatus());
        return tenant;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTenant(Long id) {
        TenantEntity tenant = getById(id);
        if (tenant == null) {
            throw new BusinessException("tenant not found");
        }
        if (tenant.getStatus() == null || tenant.getStatus() != TENANT_STATUS_FROZEN) {
            throw new BusinessException("only frozen tenants can be deleted");
        }

        tenantCleanupMapper.deleteUserRolesByTenantId(id);
        tenantCleanupMapper.deleteRolePermissionsByTenantId(id);
        tenantCleanupMapper.deleteOrderItemsByTenantId(id);
        tenantCleanupMapper.deletePaymentsByTenantId(id);
        tenantCleanupMapper.deleteRefundsByTenantId(id);
        tenantCleanupMapper.deleteOrdersByTenantId(id);
        tenantCleanupMapper.deleteCouponsByTenantId(id);
        tenantCleanupMapper.deleteCouponTemplatesByTenantId(id);
        tenantCleanupMapper.deleteProductSkusByTenantId(id);
        tenantCleanupMapper.deleteProductsByTenantId(id);
        tenantCleanupMapper.deleteCategoriesByTenantId(id);
        tenantCleanupMapper.deleteMemberPointsLogsByTenantId(id);
        tenantCleanupMapper.deleteMemberLevelsByTenantId(id);
        tenantCleanupMapper.deleteMembersByTenantId(id);
        tenantCleanupMapper.deleteShiftHandoversByTenantId(id);
        tenantCleanupMapper.deletePromotionsByTenantId(id);
        tenantCleanupMapper.deleteDailyReportsByTenantId(id);
        tenantCleanupMapper.deleteStoreSettingsByTenantId(id);
        tenantCleanupMapper.deleteUsersByTenantId(id);
        tenantCleanupMapper.deleteRolesByTenantId(id);
        tenantCleanupMapper.deleteSubscriptionsByTenantId(id);
        int deletedRows = tenantCleanupMapper.deleteTenantById(id);
        if (deletedRows == 0) {
            throw new BusinessException("tenant delete failed");
        }
    }

    @Override
    public List<TenantEntity> listAll(String keyword, Integer status) {
        return lambdaQuery()
            .like(keyword != null && !keyword.isBlank(), TenantEntity::getTenantName, keyword)
            .eq(status != null, TenantEntity::getStatus, status)
            .orderByDesc(TenantEntity::getId)
            .list();
    }

    private PackageDefinitionEntity loadEnabledPackageDefinition(Long packageDefinitionId) {
        if (packageDefinitionId == null) {
            throw new BusinessException("package definition must be selected");
        }
        PackageDefinitionEntity packageDefinition = packageDefinitionMapper.selectById(packageDefinitionId);
        if (packageDefinition == null) {
            throw new BusinessException("package definition not found");
        }
        if (packageDefinition.getStatus() == null || packageDefinition.getStatus() != 1) {
            throw new BusinessException("package definition disabled");
        }
        return packageDefinition;
    }

    private PackageDefinitionEntity loadRegistrationPackageDefinition() {
        String packageCode = getEnabledConfigValue(CONFIG_REGISTER_DEFAULT_PACKAGE, DEFAULT_PACKAGE_CODE);
        PackageDefinitionEntity packageDefinition = packageDefinitionMapper.selectOne(new LambdaQueryWrapper<PackageDefinitionEntity>()
            .eq(PackageDefinitionEntity::getPackageCode, packageCode)
            .eq(PackageDefinitionEntity::getStatus, 1)
            .last("LIMIT 1"));
        if (packageDefinition != null) {
            return packageDefinition;
        }
        packageDefinition = packageDefinitionMapper.selectOne(new LambdaQueryWrapper<PackageDefinitionEntity>()
            .eq(PackageDefinitionEntity::getStatus, 1)
            .orderByAsc(PackageDefinitionEntity::getSortOrder)
            .last("LIMIT 1"));
        if (packageDefinition == null) {
            throw new BusinessException("no enabled package definition for registration");
        }
        return packageDefinition;
    }

    private void createSubscription(TenantEntity tenant, PackageDefinitionEntity packageDefinition) {
        TenantSubscriptionEntity subscription = new TenantSubscriptionEntity();
        subscription.setTenantId(tenant.getId());
        subscription.setPackageDefinitionId(packageDefinition.getId());
        subscription.setPackageName(packageDefinition.getPackageName());
        subscription.setPackageCode(packageDefinition.getPackageCode());
        subscription.setSubscriptionPrice(packageDefinition.getPackagePrice());
        subscription.setFeatureCodes(packageDefinition.getFeatureCodes());
        subscription.setFeatureSummary(packageDefinition.getFeatureSummary());
        subscription.setStatus(resolveSubscriptionStatus(tenant.getStatus()));
        subscription.setExpireTime(tenant.getExpireTime());
        tenantSubscriptionMapper.insert(subscription);
    }

    private RoleEntity createRole(Long tenantId, String roleName, String roleCode, List<String> permissionCodes) {
        RoleEntity role = new RoleEntity();
        role.setTenantId(tenantId);
        role.setRoleName(roleName);
        role.setRoleCode(roleCode);
        role.setStatus(1);
        roleMapper.insert(role);
        bindRolePermissions(role.getId(), permissionCodes);
        return role;
    }

    private void bindRolePermissions(Long roleId, List<String> permissionCodes) {
        List<Long> permissionIds = permissionMapper.listPermissionIdsByCodes(permissionCodes);
        permissionIds.forEach(permissionId -> permissionMapper.insertRolePermission(roleId, permissionId));
    }

    private void createMerchantAdminUser(TenantEntity tenant, RoleEntity merchantAdminRole, TenantSaveRequest request) {
        String username = blankToDefault(request.getAdminUsername(), DEFAULT_ADMIN_USERNAME);
        if (userMapper.findByUsernameAndTenant(username, tenant.getId()) != null) {
            throw new BusinessException("admin username already exists");
        }
        UserEntity user = new UserEntity();
        user.setTenantId(tenant.getId());
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(blankToDefault(request.getAdminPassword(), DEFAULT_ADMIN_PASSWORD)));
        user.setNickname(tenant.getContactName());
        user.setPhone(tenant.getContactPhone());
        user.setStatus(tenant.getStatus() != null && tenant.getStatus() == TENANT_STATUS_ACTIVE ? 1 : 0);
        userMapper.insert(user);
        userRoleMapper.insert(user.getId(), merchantAdminRole.getId());
    }

    private void syncSubscriptionStatus(Long tenantId, Integer tenantStatus) {
        TenantEntity tenant = getById(tenantId);
        TenantSubscriptionEntity update = new TenantSubscriptionEntity();
        update.setStatus(resolveSubscriptionStatus(tenantStatus));
        if (tenant != null) {
            update.setExpireTime(tenant.getExpireTime());
        }
        tenantSubscriptionMapper.update(update, new LambdaUpdateWrapper<TenantSubscriptionEntity>()
            .eq(TenantSubscriptionEntity::getTenantId, tenantId));
    }

    private void syncTenantUserStatus(Long tenantId, Integer tenantStatus) {
        UserEntity update = new UserEntity();
        update.setStatus(tenantStatus != null && tenantStatus == TENANT_STATUS_ACTIVE ? 1 : 0);
        userMapper.update(update, new LambdaUpdateWrapper<UserEntity>()
            .eq(UserEntity::getTenantId, tenantId));
    }

    private void syncTenantRoleStatus(Long tenantId, Integer tenantStatus) {
        RoleEntity update = new RoleEntity();
        update.setStatus(tenantStatus != null && tenantStatus == TENANT_STATUS_ACTIVE ? 1 : 0);
        roleMapper.update(update, new LambdaUpdateWrapper<RoleEntity>()
            .eq(RoleEntity::getTenantId, tenantId));
    }

    private Integer resolveSubscriptionStatus(Integer tenantStatus) {
        return tenantStatus != null && tenantStatus == TENANT_STATUS_ACTIVE
            ? SUBSCRIPTION_STATUS_ACTIVE
            : SUBSCRIPTION_STATUS_DISABLED;
    }

    private String blankToDefault(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }

    private boolean isConfigEnabled(String configKey, boolean defaultValue) {
        String value = getEnabledConfigValue(configKey, defaultValue ? "true" : "false");
        return "true".equalsIgnoreCase(value) || "1".equals(value) || "yes".equalsIgnoreCase(value);
    }

    private int resolveTrialDays() {
        String value = getEnabledConfigValue(CONFIG_TRIAL_DAYS, String.valueOf(DEFAULT_TRIAL_DAYS));
        try {
            int days = Integer.parseInt(value);
            return days > 0 ? days : DEFAULT_TRIAL_DAYS;
        } catch (NumberFormatException ignored) {
            return DEFAULT_TRIAL_DAYS;
        }
    }

    private String getEnabledConfigValue(String configKey, String defaultValue) {
        SystemConfigEntity config = systemConfigMapper.selectOne(new LambdaQueryWrapper<SystemConfigEntity>()
            .eq(SystemConfigEntity::getConfigKey, configKey)
            .eq(SystemConfigEntity::getStatus, 1)
            .last("LIMIT 1"));
        if (config == null || config.getConfigValue() == null || config.getConfigValue().isBlank()) {
            return defaultValue;
        }
        return config.getConfigValue().trim();
    }

    private void copy(TenantSaveRequest request, TenantEntity tenant) {
        tenant.setTenantName(request.getTenantName());
        tenant.setContactName(request.getContactName());
        tenant.setContactPhone(request.getContactPhone());
        tenant.setAddress(request.getAddress());
        tenant.setLogoUrl(request.getLogoUrl());
        tenant.setStatus(request.getStatus());
        tenant.setExpireTime(request.getExpireTime());
        tenant.setAuditRemark(request.getAuditRemark());
        if (tenant.getStatus() != null && tenant.getStatus() != 0) {
            tenant.setAuditTime(LocalDateTime.now());
            tenant.setAuditorId(SecurityUtils.getLoginUser().getUserId());
        }
    }
}
