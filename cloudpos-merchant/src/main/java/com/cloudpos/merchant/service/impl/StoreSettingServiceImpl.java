package com.cloudpos.merchant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.framework.context.TenantContextHolder;
import com.cloudpos.merchant.dto.StoreSettingSaveRequest;
import com.cloudpos.merchant.entity.StoreSettingEntity;
import com.cloudpos.merchant.mapper.StoreSettingMapper;
import com.cloudpos.merchant.service.StoreSettingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 店铺设置服务实现。
 */
@Service
public class StoreSettingServiceImpl implements StoreSettingService {

    private final StoreSettingMapper storeSettingMapper;

    public StoreSettingServiceImpl(StoreSettingMapper storeSettingMapper) {
        this.storeSettingMapper = storeSettingMapper;
    }

    @Override
    public StoreSettingEntity current() {
        Long tenantId = currentTenantId();
        StoreSettingEntity current = storeSettingMapper.selectOne(new LambdaQueryWrapper<StoreSettingEntity>()
            .eq(StoreSettingEntity::getTenantId, tenantId)
            .last("LIMIT 1"));
        if (current != null) {
            return current;
        }
        StoreSettingEntity defaults = new StoreSettingEntity();
        defaults.setTenantId(tenantId);
        defaults.setStoreName("未配置店铺");
        defaults.setReceiptTemplate("STANDARD");
        defaults.setPaymentConfig("现金,微信,支付宝,会员余额");
        defaults.setStoreNotice("欢迎光临");
        return defaults;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StoreSettingEntity save(StoreSettingSaveRequest request) {
        Long tenantId = currentTenantId();
        StoreSettingEntity current = storeSettingMapper.selectOne(new LambdaQueryWrapper<StoreSettingEntity>()
            .eq(StoreSettingEntity::getTenantId, tenantId)
            .last("LIMIT 1"));
        if (current == null) {
            current = new StoreSettingEntity();
            current.setTenantId(tenantId);
        }
        current.setStoreName(request.getStoreName());
        current.setReceiptTemplate(request.getReceiptTemplate());
        current.setPaymentConfig(request.getPaymentConfig());
        current.setStoreNotice(request.getStoreNotice());
        if (current.getId() == null) {
            storeSettingMapper.insert(current);
        } else {
            storeSettingMapper.updateById(current);
        }
        return current;
    }

    private Long currentTenantId() {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            throw new BusinessException("missing tenant context");
        }
        return tenantId;
    }
}
