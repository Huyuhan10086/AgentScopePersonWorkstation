package com.woniuxy.anno;


import java.lang.annotation.*;

@Target(ElementType.METHOD) //只能添加在 方法上
@Retention(RetentionPolicy.RUNTIME) //注解是运行时生效
@Documented
public @interface PermCheck {

    String name();
}
