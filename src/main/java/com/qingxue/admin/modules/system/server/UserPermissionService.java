package com.qingxue.admin.modules.system.server;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.qingxue.admin.common.Constant;
import com.qingxue.admin.common.entity.SysUser;
import com.qingxue.admin.framework.security.LoginUser;
import com.qingxue.admin.modules.system.mapper.SysUserMapper;

@Service
public class UserPermissionService {

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 检查当前用户是否有权限操作目标用户
     *
     * @param currentUser 当前登录用户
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
     * @param targetUser 目标用户
     * @return 是否有权限
     */
    private boolean hasPermissionBasedOnRole(LoginUser currentUser, SysUser targetUser) {
        String currentRole = currentUser.getRoleKey();

        // 省级代理只能操作自己省、市、区范围内的用户
        if (currentRole.contains(Constant.ROLE_AGENT_PROVINCE)) {
            return isWithinProvinceJurisdiction(currentUser, targetUser);
        }
        // 市级代理只能操作自己市、区范围内的用户
        else if (currentRole.contains(Constant.ROLE_AGENT_CITY)) {
            return isWithinCityJurisdiction(currentUser, targetUser);
        }
        // 区级代理只能操作自己区范围内的用户
        else if (currentRole.contains(Constant.ROLE_AGENT_DISTRICT)) {
            return isWithinDistrictJurisdiction(currentUser, targetUser);
        }
        // 门店管理员只能操作自己门店范围内的用户
        else if (currentRole.contains(Constant.ROLE_STORE_MANAGER)) {
            return isWithinStoreJurisdiction(currentUser, targetUser);
        }

        return false;
    }

    /**
     * 检查目标用户是否在省级代理的管辖范围内 省代管理自己省及下属市、区的所有用户
     */
    private boolean isWithinProvinceJurisdiction(LoginUser provinceAgent, SysUser targetUser) {
        try {
            // 检查目标用户的省份代码是否与代理的省份代码一致
            if (provinceAgent.getProvinceCode() != null && targetUser.getProvinceCode() != null) {
                return provinceAgent.getProvinceCode().equals(targetUser.getProvinceCode());
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    /**
     * 检查目标用户是否在市级代理的管辖范围内 市代管理自己市及下属区的所有用户
     */
    private boolean isWithinCityJurisdiction(LoginUser cityAgent, SysUser targetUser) {
        try {
            // 检查目标用户的市代码是否与代理的市代码一致
            // 并且确保在同一省份内
            if (cityAgent.getProvinceCode() != null && targetUser.getProvinceCode() != null
                && cityAgent.getCityCode() != null && targetUser.getCityCode() != null) {
                return cityAgent.getProvinceCode().equals(targetUser.getProvinceCode())
                    && cityAgent.getCityCode().equals(targetUser.getCityCode());
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    /**
     * 检查目标用户是否在区级代理的管辖范围内 区代管理自己区的所有用户
     */
    private boolean isWithinDistrictJurisdiction(LoginUser districtAgent, SysUser targetUser) {
        try {
            // 检查目标用户的区代码是否与代理的区代码一致
            // 并且确保在同一市和省份内
            if (districtAgent.getProvinceCode() != null && targetUser.getProvinceCode() != null
                && districtAgent.getCityCode() != null && targetUser.getCityCode() != null
                && districtAgent.getDistrictCode() != null && targetUser.getDistrictCode() != null) {
                return districtAgent.getProvinceCode().equals(targetUser.getProvinceCode())
                    && districtAgent.getCityCode().equals(targetUser.getCityCode())
                    && districtAgent.getDistrictCode().equals(targetUser.getDistrictCode());
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    /**
     * 检查目标用户是否在门店管理员的管辖范围内 门店管理员只能管理自己的门店
     */
    private boolean isWithinStoreJurisdiction(LoginUser storeManager, SysUser targetUser) {
        try {
            // 门店管理员只能操作自己负责的门店
            // 这里的逻辑取决于业务需求，比如门店管理员只能管理自己门店的用户
            // 假设门店管理员只能管理与其关联的用户
            return storeManager.getDeptId().equals(targetUser.getDeptId());
        } catch (Exception e) {
            return false;
        }
    }
}
