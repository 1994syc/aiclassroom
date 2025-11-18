package com.qingxue.admin.modules.system.controller;

import com.qingxue.admin.common.Constant;
import com.qingxue.admin.common.entity.ApiResponse;
import com.qingxue.admin.common.entity.SysUser;
import com.qingxue.admin.common.entity.dto.LoginRequest;
import com.qingxue.admin.common.utils.JwtUtil;
import com.qingxue.admin.common.utils.RedisUtil;
import com.qingxue.admin.common.validation.ValidationGroups;
import com.qingxue.admin.modules.system.server.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Value("${jwt.expire}")
    private long expireSeconds;

    @Autowired
    private AuthService authService;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private RedisUtil redisUtil;

    @PostMapping("/login")
    public ApiResponse login(@Validated(ValidationGroups.Login.class) @RequestBody LoginRequest req) {
        try {
            String username = req.getUsername();
            String password = req.getPassword();
            SysUser user = authService.authenticate(username, password);
            String role = authService.getRoleKey(user.getUserId());
            String token = jwtUtil.generateToken(user.getUserId(), role);
            redisUtil.set(Constant.REDIS_TOKEN_KEY + token, username, expireSeconds);
            Map<String, Object> result = new java.util.HashMap<>();
            result.put(Constant.TOKEN, Constant.BEARER + token);
            result.put(Constant.ROLE, role);
            user.setPassword(null);
            result.put("userInfo", user);
//            result.put("username", user.getUsername());
            return ApiResponse.success(result);
        } catch (Exception e) {
            throw new BadCredentialsException("登录失败：" + e.getMessage());
        }
    }

    @PostMapping("/logout")
    public ApiResponse logout(@RequestHeader("Authorization") String auth) {
        if (auth != null && auth.startsWith(Constant.BEARER)) {
            String token = auth.substring(7);
            redisUtil.delete(Constant.REDIS_TOKEN_KEY + token);
        }
        return ApiResponse.success();
    }


}
