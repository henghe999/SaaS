package com.cloudpos.merchant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.cloudpos.framework.entity.TenantScopedEntity;
import java.math.BigDecimal;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("t_product")
@EqualsAndHashCode(callSuper = true)
public class ProductEntity extends TenantScopedEntity {

    private Long categoryId;
    private String productName;
    private String barcode;
    private BigDecimal price;
    private BigDecimal costPrice;
    private Integer stock;
    private String imageUrl;
    private Integer status;

    @TableField(exist = false)
    private List<ProductSkuEntity> skus;
}
