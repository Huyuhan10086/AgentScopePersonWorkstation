package com.woniuxy.intercepters;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@Slf4j
public class LoginLogIntercepter implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 请求方法，url地址，远程访问地址，有可能是坏人来登录你的系统。
        log.info("Request {} {} from {} ",request.getMethod(),request.getRequestURI(),request.getRemoteAddr());
        return true;
    }
}
