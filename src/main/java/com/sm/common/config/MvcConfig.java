package com.sm.common.config;

import com.sm.common.interceptors.AuthGlobalFilter;
import com.sm.common.interceptors.UserinfoInterceptor;
import com.sm.config.AuthProperties;
import com.sm.utils.JwtTool;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
@Configuration
@ConditionalOnClass(DispatcherServlet.class)
@RequiredArgsConstructor
public class MvcConfig implements WebMvcConfigurer {
    private final AuthProperties authProperties;
    private final JwtTool jwtTool;
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
//        registry.addInterceptor(new AuthGlobalFilter(authProperties, jwtTool));
        registry.addInterceptor(new UserinfoInterceptor(authProperties, jwtTool));
    }
}
