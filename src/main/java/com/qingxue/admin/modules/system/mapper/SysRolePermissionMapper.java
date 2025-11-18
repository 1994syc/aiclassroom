package com.qingxue.admin.modules.system.mapper;
import org.apache.ibatis.annotations.*;
import java.util.List;
@Mapper
public interface SysRolePermissionMapper {
    @Insert("INSERT INTO sys_role_permission(role_id,permission_id) VALUES(#{roleId},#{permId})")
    int insert(@Param("roleId") Long roleId, @Param("permId") Long permId);

    @Select("SELECT permission_id FROM sys_role_permission WHERE role_id = #{roleId}")
    List<Long> findPermIdsByRoleId(Long roleId);

    @Delete("DELETE FROM sys_role_permission WHERE role_id=#{roleId} AND permission_id=#{permId}")
    int delete(@Param("roleId") Long roleId, @Param("permId") Long permId);
}
