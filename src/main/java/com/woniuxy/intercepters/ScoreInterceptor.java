// intercepters/ScoreInterceptor.java
package com.woniuxy.intercepters;

import com.woniuxy.anno.ScoreCheck;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class ScoreInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (handler instanceof HandlerMethod method) {
            ScoreCheck annotation = method.getMethodAnnotation(ScoreCheck.class);
            if (annotation != null) {
                int score = annotation.score();
            }
        }
        return true;
    }
}