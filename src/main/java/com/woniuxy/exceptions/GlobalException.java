package com.woniuxy.exceptions;

import lombok.Data;
import org.springframework.http.HttpStatus;


@Data
public class GlobalException extends RuntimeException {
    private final Integer code;
    private final String message;
    public GlobalException(String message) {
        this(HttpStatus.BAD_REQUEST.value(), message);
    }

    public GlobalException(Integer code,String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public static GlobalException unauthorized() {
        return new GlobalException(HttpStatus.UNAUTHORIZED.value(),"认证失败，请重新登录！");
    }
    public static GlobalException forbidden() {
        return new GlobalException(HttpStatus.FORBIDDEN.value(),"拒绝访问，请重新登录！");
    }
    public static GlobalException notFound() {
        return new GlobalException(HttpStatus.NOT_FOUND.value(),"路径错误！");
    }
}
