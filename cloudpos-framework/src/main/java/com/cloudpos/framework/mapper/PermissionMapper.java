package com.cloudpos.framework.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PermissionMapper {

    @Select({
        "SELECT DISTINCT p.permission_code",
        "FROM t_permission p",
        "INNER JOIN t_role_permission rp ON p.id = rp.permission_id",
        "INNER JOIN t_user_role ur ON ur.role_id = rp.role_id",
        "WHERE ur.user_id = #{userId}"
    })
    List<String> listPermissionCodesByUserId(@Param("userId") Long userId);

    @Select({
        "SELECT r.role_code",
        "FROM t_role r",
        "INNER JOIN t_user_role ur ON ur.role_id = r.id",
        "WHERE ur.user_id = #{userId}",
        "ORDER BY r.id ASC",
        "LIMIT 1"
    })
    String getPrimaryRoleCodeByUserId(@Param("userId") Long userId);

    @Select({
        "<script>",
        "SELECT id",
        "FROM t_permission",
        "WHERE permission_code IN",
        "<foreach collection='codes' item='code' open='(' separator=',' close=')'>",
        "  #{code}",
        "</foreach>",
        "</script>"
    })
    List<Long> listPermissionIdsByCodes(@Param("codes") List<String> codes);

    @Insert("INSERT IGNORE INTO t_role_permission (role_id, permission_id) VALUES (#{roleId}, #{permissionId})")
    void insertRolePermission(@Param("roleId") Long roleId, @Param("permissionId") Long permissionId);
}
