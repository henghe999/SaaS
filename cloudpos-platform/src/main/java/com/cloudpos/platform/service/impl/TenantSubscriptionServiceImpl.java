package com.cloudpos.platform.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.platform.dto.TenantSubscriptionSaveRequest;
import com.cloudpos.platform.entity.TenantSubscriptionEntity;
import com.cloudpos.platform.mapper.TenantSubscriptionMapper;
import com.cloudpos.platform.service.TenantSubscriptionService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TenantSubscriptionServiceImpl extends ServiceImpl<TenantSubscriptionMapper, TenantSubscriptionEntity>
    implements TenantSubscriptionService {

    @Override
    public TenantSubscriptionEntity create(TenantSubscriptionSaveRequest request) {
        TenantSubscriptionEntity entity = new TenantSubscriptionEntity();
        copy(request, entity);
        save(entity);
        return entity;
    }

    @Override
    public TenantSubscriptionEntity update(Long id, TenantSubscriptionSaveRequest request) {
        TenantSubscriptionEntity entity = getById(id);
        if (entity == null) {
            throw new BusinessException("subscription not found");
        }
        copy(request, entity);
        updateById(entity);
        return entity;
    }

    @Override
    public List<TenantSubscriptionEntity> listAll() {
        return lambdaQuery().orderByDesc(TenantSubscriptionEntity::getCreateTime).list();
    }

    private void copy(TenantSubscriptionSaveRequest request, TenantSubscriptionEntity entity) {
        entity.setTenantId(request.getTenantId());
        entity.setPackageName(request.getPackageName());
        entity.setPackageCode(request.getPackageCode());
        entity.setStatus(request.getStatus());
        entity.setExpireTime(request.getExpireTime());
    }
}
