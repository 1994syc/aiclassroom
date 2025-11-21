package com.qingxue.admin.common.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.qingxue.admin.framework.filter.RequestLoggingFilter;

@Configuration
public class SimpleLoggingConfig implements WebMvcConfigurer {

    @Bean
    public FilterRegistrationBean<RequestLoggingFilter> loggingFilter() {
        FilterRegistrationBean<RequestLoggingFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new RequestLoggingFilter());
        registrationBean.addUrlPatterns("/api/*"); // 只对API请求记录日志
        registrationBean.setOrder(1); // 设置过滤器顺序
        return registrationBean;
    }
}
