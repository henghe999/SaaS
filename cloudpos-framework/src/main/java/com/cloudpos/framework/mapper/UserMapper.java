package com.cloudpos.framework.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudpos.framework.entity.UserEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<UserEntity> {

    @Select({
        "<script>",
        "SELECT id, tenant_id, username, password, nickname, phone, status, create_time, update_time",
        "FROM t_user",
        "WHERE username = #{username}",
        "<if test='tenantId != null'>AND tenant_id = #{tenantId}</if>",
        "<if test='tenantId == null'>AND (tenant_id IS NULL OR tenant_id = 0)</if>",
        "LIMIT 1",
        "</script>"
    })
    UserEntity findByUsernameAndTenant(@Param("username") String username, @Param("tenantId") Long tenantId);
}
