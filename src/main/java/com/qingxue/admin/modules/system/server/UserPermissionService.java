package com.qingxue.admin.modules.system.server;

import com.qingxue.admin.common.Constant;
import com.qingxue.admin.common.entity.SysUser;
import com.qingxue.admin.framework.security.LoginUser;
import com.qingxue.admin.modules.system.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserPermissionService {

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 检查当前用户是否有权限操作目标用户
     *
     * @param currentUser  当前登录用户
     * @param targetUserId 目标用户ID
     * @return 是否有权限
     */
    public boolean hasPermissionToOperateUser(LoginUser currentUser, Long targetUserId) {
        // 管理员拥有所有权限
        if (currentUser.getRoleKey().contains(Constant.ROLE_ADMIN)) {
            return true;
        }

        // 获取目标用户信息
        SysUser targetUser = sysUserMapper.selectByUserId(targetUserId);
        if (targetUser == null) {
            return false;
        }

        // 检查是否是自己
        if (currentUser.getUserId().equals(targetUserId)) {
            return true;
        }

        // 根据不同角色检查权限
        return hasPermissionBasedOnRole(currentUser, targetUser);
    }

    /**
     * 检查当前用户是否有权限操作目标用户
     *
     * @param currentUser    当前登录用户
     * @param targetUsername 目标用户名
     * @return 是否有权限
     */
    public boolean hasPermissionToOperateUser(LoginUser currentUser, String targetUsername) {
        // 管理员拥有所有权限
        if (currentUser.getRoleKey().contains(Constant.ROLE_ADMIN)) {
            return true;
        }

        // 获取目标用户信息
        SysUser targetUser = sysUserMapper.selectByUsername(targetUsername);
        if (targetUser == null) {
            return false;
        }

        // 检查是否是自己
        if (currentUser.getUsername().equals(targetUsername)) {
            return true;
        }

        // 根据不同角色检查权限
        return hasPermissionBasedOnRole(currentUser, targetUser);
    }

    /**
     * 根据角色检查权限
     *
     * @param currentUser 当前用户
     * @param targetUser  目标用户
     * @return 是否有权限
     */
    private boolean hasPermissionBasedOnRole(LoginUser currentUser, SysUser targetUser) {
        String currentRole = currentUser.getRoleKey();
        Long currentUserId = currentUser.getUserId();

        // 省级代理只能操作市级和区级代理
        if (currentRole.contains(Constant.ROLE_AGENT_PROVINCE)) {
            return isProvinceAgentHasPermission(currentUser, targetUser);
        }
        // 市级代理只能操作区级代理
        else if (currentRole.contains(Constant.ROLE_AGENT_CITY)) {
            return isCityAgentHasPermission(currentUser, targetUser);
        }
        // 区级代理只能操作自己
        else if (currentRole.contains(Constant.ROLE_AGENT_DISTRICT)) {
            return false; // 区级代理只能操作自己，前面已经检查过了
        }
        // 门店管理员只能操作自己
        else if (currentRole.contains(Constant.ROLE_STORE_MANAGER)) {
            return false; // 门店管理员只能操作自己，前面已经检查过了
        }

        return false;
    }

    /**
     * 省级代理权限检查
     */
    private boolean isProvinceAgentHasPermission(LoginUser currentUser, SysUser targetUser) {
        // 获取目标用户的角色
        String targetRole = sysUserMapper.selectRoleKeyByUserId(targetUser.getUserId());

        // 省级代理可以操作市级代理和区级代理
        if (targetRole.contains(Constant.ROLE_AGENT_CITY) || targetRole.contains(Constant.ROLE_AGENT_DISTRICT)) {
            // 还需要检查区域权限，确保目标用户在当前用户的管辖范围内
            return isWithinProvinceJurisdiction(currentUser, targetUser);
        }

        return false;
    }

    /**
     * 市级代理权限检查
     */
    private boolean isCityAgentHasPermission(LoginUser currentUser, SysUser targetUser) {
        // 获取目标用户的角色
        String targetRole = sysUserMapper.selectRoleKeyByUserId(targetUser.getUserId());

        // 市级代理只能操作区级代理
        if (targetRole.contains(Constant.ROLE_AGENT_DISTRICT)) {
            // 还需要检查区域权限，确保目标用户在当前用户的管辖范围内
            return isWithinCityJurisdiction(currentUser, targetUser);
        }

        return false;
    }

    /**
     * 检查目标用户是否在省级代理的管辖范围内
     */
    private boolean isWithinProvinceJurisdiction(LoginUser provinceAgent, SysUser targetUser) {
        // 这里需要根据具体的业务逻辑来实现
        // 例如检查目标用户的province_code是否与代理的province_code一致
        // 由于具体实现依赖于业务数据结构，这里提供一个示例框架
        try {
            // 示例逻辑：检查省份代码是否匹配
            if (provinceAgent.getProvinceCode() != null && targetUser.getProvinceCode() != null) {
                return provinceAgent.getProvinceCode().equals(targetUser.getProvinceCode());
            }
        } catch (Exception e) {
            // 处理可能的异常
            return false;
        }
        return false;
    }

    /**
     * 检查目标用户是否在市级代理的管辖范围内
     */
    private boolean isWithinCityJurisdiction(LoginUser cityAgent, SysUser targetUser) {
        // 这里需要根据具体的业务逻辑来实现
        // 例如检查目标用户的city_code是否与代理的city_code一致
        try {
            // 示例逻辑：检查城市代码是否匹配
            if (cityAgent.getCityCode() != null && targetUser.getCityCode() != null) {
                return cityAgent.getCityCode().equals(targetUser.getCityCode());
            }
        } catch (Exception e) {
            // 处理可能的异常
            return false;
        }
        return false;
    }
}
