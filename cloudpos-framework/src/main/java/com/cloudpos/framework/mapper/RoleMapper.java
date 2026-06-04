package com.cloudpos.framework.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudpos.framework.entity.RoleEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 角色数据访问接口。
 */
@Mapper
public interface RoleMapper extends BaseMapper<RoleEntity> {

    /**
     * 根据租户和角色编码查询角色。
     *
     * @param tenantId 租户ID
     * @param roleCode 角色编码
     * @return 角色实体
     */
    @Select({
        "SELECT id, tenant_id, role_name, role_code, status, create_time, update_time",
        "FROM t_role",
        "WHERE tenant_id = #{tenantId} AND role_code = #{roleCode}",
        "LIMIT 1"
    })
    RoleEntity findByTenantAndRoleCode(@Param("tenantId") Long tenantId, @Param("roleCode") String roleCode);
}
