package com.cloudpos.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudpos.framework.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 平台系统配置实体。
 */
@Data
@TableName("t_system_config")
@EqualsAndHashCode(callSuper = true)
public class SystemConfigEntity extends BaseEntity {

    private String configGroup;
    private String configKey;
    private String configName;
    private String configValue;
    private Integer status;
    private String remark;
}
