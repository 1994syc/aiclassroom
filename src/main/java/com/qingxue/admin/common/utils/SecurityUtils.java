package com.qingxue.admin.common.utils;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import com.qingxue.admin.common.Constant;
import com.qingxue.admin.framework.security.LoginUser;

/**
 * 安全工具类 提供密码处理、用户认证等安全相关的工具方法
 */
@Component
public class SecurityUtils {

    private static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 获取当前登录用户信息
     *
     * @return 当前用户信息
     * @throws BadCredentialsException 如果无法获取当前用户信息
     */
    public static LoginUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser) {
            return (LoginUser)authentication.getPrincipal();
        }
        throw new BadCredentialsException("无法获取当前用户信息,请重新登录");
    }

    /**
     * 验证原始密码和加密密码是否匹配
     *
     * @param rawPassword 原始密码
     * @param encodedPassword 加密后的密码
     * @return 是否匹配
     */
    public static boolean matches(CharSequence rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    /**
     * 加密密码
     *
     * @param rawPassword 原始密码
     * @return 加密后的密码
     */
    public static String encode(CharSequence rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    /**
     * 生成默认密码（明文） 规则：如果用户名长度>=6，取后6位；否则使用系统默认密码
     *
     * @param username 用户名
     * @return 默认密码明文
     */
    public static String getDefaultPassword(String username) {
        if (username == null || username.isEmpty()) {
            return Constant.DEFAULT_PASSWORD;
        }
        return username.length() >= 6 ? username.substring(username.length() - 6) : Constant.DEFAULT_PASSWORD;
    }

    /**
     * 获取加密后的默认密码
     *
     * @param username 用户名
     * @return 加密后的默认密码
     */
    public static String getEncodedDefaultPassword(String username) {
        String defaultPassword = getDefaultPassword(username);
        return encode(defaultPassword);
    }
}