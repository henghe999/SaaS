package com.cloudpos.merchant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudpos.framework.entity.TenantScopedEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("t_category")
@EqualsAndHashCode(callSuper = true)
public class CategoryEntity extends TenantScopedEntity {

    private String categoryName;
    private Integer sortOrder;
    private Integer status;
}
