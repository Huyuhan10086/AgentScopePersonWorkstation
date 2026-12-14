package com.woniuxy.config;

import com.woniuxy.intercepters.AuthIntercepter;
import com.woniuxy.intercepters.LoginLogIntercepter;
import com.woniuxy.intercepters.PermissionInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {
    private final LoginLogIntercepter loginLogIntercepter;
    private final AuthIntercepter authIntercepter;
    private final PermissionInterceptor permissionInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginLogIntercepter)
                .order(1)
                .addPathPatterns("/**"); //所有请求都要被拦截
        registry.addInterceptor(authIntercepter)
                .order(2) //越小优先级越高
                .excludePathPatterns("/auth/login","/auth/captcha","/auth/register","/agent/chat") //过滤掉不用拦截的接口
                .addPathPatterns("/auth/**", "/interview/**", "/work/**"); //要被拦截的
        registry.addInterceptor(permissionInterceptor).order(0).addPathPatterns("/**");
    }
}
