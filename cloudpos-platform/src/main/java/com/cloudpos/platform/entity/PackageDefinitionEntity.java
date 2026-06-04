package com.cloudpos.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudpos.framework.entity.BaseEntity;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 平台套餐定义实体。
 */
@Data
@TableName("t_package_definition")
@EqualsAndHashCode(callSuper = true)
public class PackageDefinitionEntity extends BaseEntity {

    private String packageName;
    private String packageCode;
    private BigDecimal packagePrice;
    private String featureCodes;
    private String featureSummary;
    private Integer sortOrder;
    private Integer status;
}
