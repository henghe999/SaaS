package com.cloudpos.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("t_user")
@EqualsAndHashCode(callSuper = true)
public class UserEntity extends TenantScopedEntity {

    private String username;
    private String password;
    private String nickname;
    private String phone;
    private Integer status;
}
