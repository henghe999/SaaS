package com.cloudpos.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cloudpos.platform.dto.TenantSubscriptionSaveRequest;
import com.cloudpos.platform.entity.TenantSubscriptionEntity;
import java.util.List;

public interface TenantSubscriptionService extends IService<TenantSubscriptionEntity> {

    TenantSubscriptionEntity create(TenantSubscriptionSaveRequest request);

    TenantSubscriptionEntity update(Long id, TenantSubscriptionSaveRequest request);

    List<TenantSubscriptionEntity> listAll();
}
