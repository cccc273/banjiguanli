package com.example.banjiguanli.config;

import com.example.banjiguanli.interceptor.LoginInterceptor;
import com.example.banjiguanli.interceptor.RoleInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final LoginInterceptor loginInterceptor;
    private final RoleInterceptor roleInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/login", "/api/auth/login", "/css/**", "/js/**",
                        "/images/**", "/favicon.ico", "/error", "/error/**",
                        "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**");
        registry.addInterceptor(roleInterceptor).addPathPatterns("/**");
    }
}
