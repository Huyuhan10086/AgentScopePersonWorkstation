package com.woniuxy.intercepters;

import com.woniuxy.anno.PermCheck;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.lang.reflect.Method;
import java.util.Arrays;


@Component
@Slf4j
public class PermissionInterceptor implements HandlerInterceptor {
    // 假设这个就是当前登录用户的所有权限
    private static final String[] PERMS = {"login::any","user::edit"};
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 后面要用，判断是否是这个类型，同时赋值（不用强转，直接就转换赋值）
        if(handler instanceof HandlerMethod handlerMethod){
            Method method = handlerMethod.getMethod();
            log.info("controller的方法名：{}",method.getName());
            //反射获取controller方法上的注解
            Arrays.stream(method.getAnnotations()).forEach(System.out::println);
            // 判断是否有权限注解
            PermCheck annotation = method.getAnnotation(PermCheck.class);
            if (annotation == null){
                //表示没有添加权限注解，直接放行
                return  true;
            }else{
                String name = annotation.name();
                log.info("你配置的权限是:{}",name);
                // 通过当前登录的用户，获取它的角色，通过角色获取所有的权限字符
                if (Arrays.asList(PERMS).contains(name)){
                    //存在这个权限字符，表示，允许访问
                    return true;
                }else {
                    log.error("当前用户{},没有{}权限",request.getAttribute("username")+"",name);
                    return false;
                }
            }
        }
        return true;
    }
}
