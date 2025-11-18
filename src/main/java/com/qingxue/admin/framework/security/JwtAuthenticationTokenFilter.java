package com.qingxue.admin.framework.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qingxue.admin.common.Constant;
import com.qingxue.admin.common.utils.JwtUtil;
import com.qingxue.admin.common.utils.RedisUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 从请求头中读取 Authorization: Bearer <token>
 * 验证 JWT，并从 Redis 校验 token 是否存在（以实现主动登出）。
 */
@Component
public class JwtAuthenticationTokenFilter extends OncePerRequestFilter {
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private UserDetailsServiceImpl userDetailsService;
    @Autowired
    private ObjectMapper objectMapper; // 在类中注入


    private String getToken(HttpServletRequest request) {
        String bearer = request.getHeader(Constant.AUTHORIZATION);
        if (bearer != null && bearer.startsWith(Constant.BEARER)) {
            return bearer.substring(7);
        }
        return null;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String token = getToken(request);
        if (token != null) {
            try {
                Claims claims = jwtUtil.parseToken(token);
                String userId = claims.getSubject();
                String role = (String) claims.get(Constant.ROLE);
                // check token in redis
                String stored = redisUtil.get(Constant.REDIS_TOKEN_KEY + token);
                if (stored != null) {
                    // load user details
                    LoginUser lu = (LoginUser) userDetailsService.loadUserByUsername(stored); // stored contains username
                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(lu, null, lu.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (ExpiredJwtException ex) {
                writeErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "会话过期，请重新登录");
                return;
            } catch (Exception ex) {
                logger.error("JWT 验证异常", ex);
                writeErrorResponse(response, HttpServletResponse.SC_BAD_REQUEST, "无效的认证信息");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    // 工具方法
    private void writeErrorResponse(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> body = new HashMap<>();
        body.put("code", status);
        body.put("message", message);
        body.put("data", null);
        body.put("timestamp", System.currentTimeMillis());
        logger.info("response body : " + body);
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
