package com.qingxue.admin.modules.auth.controller;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qingxue.admin.common.R;
import com.qingxue.admin.common.utils.JwtUtil;
import com.qingxue.admin.common.utils.RedisService;
import com.qingxue.admin.modules.system.domain.SysUser;
import com.qingxue.admin.modules.system.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private RedisService redisService;
    @Autowired private SysUserMapper userMapper;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private BCryptPasswordEncoder passwordEncoder;
    @PostMapping("/login")
    public R<Map<String,Object>> login(@RequestBody Map<String,String> body){
        String username = body.get("username"); String password = body.get("password");
        try{
            Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
            SecurityContextHolder.getContext().setAuthentication(auth);
            SysUser u = userMapper.selectUserByUsername(username);
            String token = jwtUtil.generateToken(u.getUserId(), username, ""); // roleKey resolved in UserDetailsService
            long ttl = jwtUtil.parseClaims(token).getExpiration().getTime() - System.currentTimeMillis();
            redisService.set("login_token:"+u.getUserId(), token, ttl);
            // store minimal user info
            try{ redisService.set("login_user:"+u.getUserId(), objectMapper.writeValueAsString(u), ttl); }catch(Exception e){}
            Map<String,Object> d = new HashMap<>(); d.put("token", token); d.put("user", u);
            return R.ok(d);
        }catch(Exception ex){
            return R.fail(401, "用户名或密码错误");
        }
    }
    @PostMapping("/logout")
    public R<?> logout(@RequestHeader(value="Authorization", required=false) String auth){
        if(auth==null || !auth.startsWith("Bearer ")) return R.fail(400, "无token");
        String token = auth.substring(7);
        Long uid = jwtUtil.getUserId(token);
        if(uid!=null){ redisService.del("login_token:"+uid); redisService.del("login_user:"+uid); }
        return R.ok(null);
    }
    @GetMapping("/me")
    public R<?> me(@RequestHeader(value="Authorization", required=false) String auth){
        if(auth==null || !auth.startsWith("Bearer ")) return R.fail(401, "unauth");
        String token = auth.substring(7);
        Long uid = jwtUtil.getUserId(token);
        if(uid==null) return R.fail(401, "unauth");
        String json = redisService.get("login_user:"+uid);
        if(json==null) return R.fail(401, "unauth");
        try{ Object o = objectMapper.readValue(json, Object.class); return R.ok(o); }catch(Exception e){ return R.fail(500, e.getMessage()); }
    }
}
