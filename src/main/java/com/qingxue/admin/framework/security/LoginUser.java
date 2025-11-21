package com.qingxue.admin.framework.security;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import lombok.Data;

@Data
public class LoginUser implements UserDetails {
    private final Long userId;
    private final String username;
    private final String password;
    private final String roleKey;
    private String provinceCode;
    private String cityCode;
    private String districtCode;
    private Long deptId;
    private Integer deptType;

    public LoginUser(Long userId, String username, String password, String roleKey) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.roleKey = roleKey;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return java.util.Collections.singletonList((GrantedAuthority)() -> roleKey);
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
