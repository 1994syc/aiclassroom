package com.qingxue.admin.common.config;

import com.qingxue.admin.framework.filter.DetailedLoggingFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SimpleLoggingConfig implements WebMvcConfigurer {

    @Bean
    public FilterRegistrationBean<DetailedLoggingFilter> loggingFilter() {
        FilterRegistrationBean<DetailedLoggingFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new DetailedLoggingFilter());
        registrationBean.addUrlPatterns("/api/*"); // 只对API请求记录日志
        registrationBean.setOrder(1); // 设置过滤器顺序
        return registrationBean;
    }
}
