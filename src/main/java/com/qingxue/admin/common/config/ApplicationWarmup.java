package com.qingxue.admin.common.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import com.qingxue.admin.common.Constant;
import com.qingxue.admin.common.utils.JwtUtil;
import com.qingxue.admin.modules.system.mapper.SysUserMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class ApplicationWarmup {

    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @EventListener(ApplicationReadyEvent.class)
    public void warmup() {
        // 在单独线程中进行预热，避免阻塞应用启动完成事件
        new Thread(() -> {
            try {
                log.info("开始应用预热...");
                // 预热JWT工具
                long startTime = System.currentTimeMillis();
                jwtUtil.generateToken(1L, Constant.ROLE_ADMIN);
                log.info("JWT工具预热完成，耗时: {} ms", (System.currentTimeMillis() - startTime));

                // 预热Redis连接
                startTime = System.currentTimeMillis();
                redisTemplate.hasKey("warmup");
                log.info("Redis连接预热完成，耗时: {} ms", (System.currentTimeMillis() - startTime));
                // 预热数据库连接
                startTime = System.currentTimeMillis();
                sysUserMapper.selectByUsername("admin");
                log.info("数据库连接预热完成，耗时: {} ms", (System.currentTimeMillis() - startTime));
                // 预热密码编码器
                startTime = System.currentTimeMillis();
                passwordEncoder.encode("test");
                log.info("密码编码器预热完成，耗时: {} ms", (System.currentTimeMillis() - startTime));
                log.info("应用预热完成！");
            } catch (Exception e) {
                log.error("预热过程中出现异常: " + e.getMessage());
            }
        }, "Application-Warmup-Thread").start();
    }
}
