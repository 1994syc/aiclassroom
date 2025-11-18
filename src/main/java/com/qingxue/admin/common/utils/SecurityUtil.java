package com.qingxue.admin.common.utils;

import com.qingxue.admin.common.Constant;
import com.qingxue.admin.framework.security.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtil {

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    /**
     * 获取当前登录用户信息
     *
     * @return 当前用户信息
     */
    public static LoginUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser) {
            LoginUser loginUser = (LoginUser) authentication.getPrincipal();
            return loginUser;
        }
        throw new BadCredentialsException("无法获取当前用户信息,请重新登录");
    }

    public String getDefaultPassword(String username) {
        String pwd = username.length() >= 6 ?
                username.substring(username.length() - 6) :
                Constant.DEFAULT_PASSWORD;
        return passwordEncoder.encode(pwd);
    }


}