package com.cloudpos.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("t_permission")
@EqualsAndHashCode(callSuper = true)
public class PermissionEntity extends BaseEntity {

    private String permissionName;
    private String permissionCode;
}
