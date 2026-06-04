package com.cloudpos.framework.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户与角色关联访问接口。
 */
@Mapper
public interface UserRoleMapper {

    /**
     * 删除用户全部角色关联。
     *
     * @param userId 用户ID
     */
    @Delete("DELETE FROM t_user_role WHERE user_id = #{userId}")
    void deleteByUserId(@Param("userId") Long userId);

    /**
     * 新增用户角色关联。
     *
     * @param userId 用户ID
     * @param roleId 角色ID
     */
    @Insert("INSERT INTO t_user_role (user_id, role_id) VALUES (#{userId}, #{roleId})")
    void insert(@Param("userId") Long userId, @Param("roleId") Long roleId);

    /**
     * 查询用户主角色编码。
     *
     * @param userId 用户ID
     * @return 主角色编码
     */
    @Select({
        "SELECT r.role_code",
        "FROM t_user_role ur",
        "INNER JOIN t_role r ON r.id = ur.role_id",
        "WHERE ur.user_id = #{userId}",
        "ORDER BY r.id ASC",
        "LIMIT 1"
    })
    String getPrimaryRoleCodeByUserId(@Param("userId") Long userId);

    /**
     * 查询某租户指定角色的用户ID列表。
     *
     * @param tenantId 租户ID
     * @param roleCode 角色编码
     * @return 用户ID列表
     */
    @Select({
        "SELECT ur.user_id",
        "FROM t_user_role ur",
        "INNER JOIN t_role r ON r.id = ur.role_id",
        "INNER JOIN t_user u ON u.id = ur.user_id",
        "WHERE u.tenant_id = #{tenantId} AND r.role_code = #{roleCode}",
        "ORDER BY ur.user_id DESC"
    })
    List<Long> listUserIdsByTenantAndRoleCode(@Param("tenantId") Long tenantId, @Param("roleCode") String roleCode);
}
