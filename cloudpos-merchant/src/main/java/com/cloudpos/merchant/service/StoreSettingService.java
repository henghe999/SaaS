package com.cloudpos.merchant.service;

import com.cloudpos.merchant.dto.StoreSettingSaveRequest;
import com.cloudpos.merchant.entity.StoreSettingEntity;

/**
 * 店铺设置服务接口。
 */
public interface StoreSettingService {

    StoreSettingEntity current();

    StoreSettingEntity save(StoreSettingSaveRequest request);
}
