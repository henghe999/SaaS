package com.cloudpos.merchant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudpos.framework.entity.TenantScopedEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 店铺设置实体。
 */
@Data
@TableName("t_store_setting")
@EqualsAndHashCode(callSuper = true)
public class StoreSettingEntity extends TenantScopedEntity {

    private String storeName;
    private String receiptTemplate;
    private String paymentConfig;
    private String storeNotice;
}
