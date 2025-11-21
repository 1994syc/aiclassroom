package com.qingxue.admin.modules.system.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.qingxue.admin.common.entity.SysUser;
import com.qingxue.admin.common.entity.dto.UserRequest;

@Mapper
public interface SysUserMapper {

    SysUser selectByUsername(@Param("username") String username);

    String selectRoleKeyByUserId(@Param("userId") Long userId);

    SysUser selectByUserId(@Param("userId") Long userId);

    int insertUser(SysUser user);

    int updateUserDept(@Param("userId") Long userId, @Param("deptId") Long deptId, @Param("deptType") Integer deptType);

    int insertUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);

    int deleteUserRole(@Param("userId") Long userId);

    // 添加修改密码方法
    int updatePassword(@Param("userId") Long userId, @Param("password") String password);

    // 添加删除用户方法（逻辑删除）
    int deleteUser(@Param("username") String username);

    // 分页查询用户列表 支持条件搜索
    List<SysUser> selectUserList(@Param("userRequest") UserRequest request, @Param("isAdmin") boolean isAdmin);

    int updateUserInfo(SysUser sysUser);

}
