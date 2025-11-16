package com.yhd.order_taking_system.config;

import com.yhd.order_taking_system.interceptor.ClientJWTInterceptor;
import com.yhd.order_taking_system.interceptor.JWTInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class InterceptorConfig implements WebMvcConfigurer {

    @Autowired
    private JWTInterceptor jwtInterceptor;

    @Autowired
    private ClientJWTInterceptor clientJWTInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
// 管理员端拦截器
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/admin/**", "/category/**", "/contentAudit/**", "/order/**", "/package/**", "/photographer/**", "/user/**")
                .excludePathPatterns("/admin/login", "/admin/logout", "/admin/register", "/admin/refresh")
                .excludePathPatterns("/upload/**")  // 排除上传路径
                .excludePathPatterns("/v3/**", "/swagger-ui/**");

// 客户端拦截器
        registry.addInterceptor(clientJWTInterceptor)
                .addPathPatterns("/client/**")
                .addPathPatterns("/wx_login/**")
                .excludePathPatterns("/wx_login/login", "/wx_login/refresh", "/api/public/getPublicKey")
                .excludePathPatterns("/v3/**", "/swagger-ui/**");

    }
}