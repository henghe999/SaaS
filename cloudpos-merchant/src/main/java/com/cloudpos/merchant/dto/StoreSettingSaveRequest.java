package com.cloudpos.merchant.dto;

import javax.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 店铺设置保存请求。
 */
@Data
public class StoreSettingSaveRequest {

    @NotBlank(message = "storeName cannot be blank")
    private String storeName;

    private String receiptTemplate;
    private String paymentConfig;
    private String storeNotice;
}
