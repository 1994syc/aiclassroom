package com.qingxue.admin.config;

import com.qingxue.admin.framework.interceptor.DataScopeMybatisInterceptor;
import org.apache.ibatis.plugin.Interceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MybatisConfig {
    @Bean
    public Interceptor dataScopeInterceptor() {
        return new DataScopeMybatisInterceptor();
    }
}
