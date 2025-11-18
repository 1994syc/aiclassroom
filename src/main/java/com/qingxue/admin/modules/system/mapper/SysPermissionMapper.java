package com.qingxue.admin.modules.system.mapper;
import com.qingxue.admin.modules.system.domain.SysPermission;
import org.apache.ibatis.annotations.*;
import java.util.List;
@Mapper
public interface SysPermissionMapper {
    @Select("SELECT * FROM sys_permission WHERE permission_key = #{key}")
    SysPermission selectByKey(String key);

    @Select("SELECT p.* FROM sys_permission p JOIN sys_role_permission rp ON p.permission_id=rp.permission_id WHERE rp.role_id=#{roleId}")
    List<SysPermission> selectByRoleId(Long roleId);

    @Select("SELECT p.* FROM sys_permission p JOIN sys_role_permission rp ON p.permission_id=rp.permission_id JOIN sys_user_role ur ON ur.role_id=rp.role_id WHERE ur.user_id=#{userId}")
    List<SysPermission> selectByUserId(Long userId);

    @Select("SELECT * FROM sys_permission ORDER BY permission_id DESC")
    List<SysPermission> selectAll();
    @Delete("DELETE FROM sys_permission WHERE permission_id = #{id}")
    int deleteById(Long id);

    @Insert("INSERT INTO sys_permission(permission_name,permission_key,description) VALUES(#{permissionName},#{permissionKey},#{description})")
    @Options(useGeneratedKeys=true, keyProperty="permissionId")
    int insert(SysPermission p);
}
