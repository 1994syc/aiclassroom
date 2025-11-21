package com.qingxue.admin.framework.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.qingxue.admin.common.entity.SysUser;
import com.qingxue.admin.modules.system.mapper.SysUserMapper;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null)
            throw new UsernameNotFoundException("用户不存在");

        String roleKey = sysUserMapper.selectRoleKeyByUserId(user.getUserId());
        LoginUser lu = new LoginUser(user.getUserId(), user.getUsername(), user.getPassword(), roleKey);

        lu.setProvinceCode(user.getProvinceCode());
        lu.setCityCode(user.getCityCode());
        lu.setDistrictCode(user.getDistrictCode());
        lu.setDeptId(user.getDeptId());
        lu.setDeptType(user.getDeptType());

        return lu;
    }
}
