package com.woniuxy.utils;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder //建造者模式，直接直接  .....就可以 完成内部属性数据的封装。
@NoArgsConstructor
@AllArgsConstructor
public class R<T> implements Serializable {
    private Integer code; //内部响应码：公司自定义，每家公司会不太一样，有的20000，表示成功。
    private String message; //响应的消息
    private T data;  //泛型的一个 实体对象，简单理解为Object
    private Long timestamp;

    public static <T> R<T> success(T data) {
        return R.<T>builder()
                .code(200)
                .message("success")
                .data(data)
                .timestamp(System.currentTimeMillis())
                .build();
    }

    public static <T> R<T> success(String message, T data) {
        return R.<T>builder()
                .code(200)
                .message(message)
                .data(data)
                .timestamp(System.currentTimeMillis())
                .build();
    }

    public static <T> R<T> fail(Integer code, String message) {
        return R.<T>builder()
                .code(code)
                .message(message)
                .timestamp(System.currentTimeMillis())
                .build();
    }

    public static <T> R<T> fail(String message) {
        return fail(500, message);
    }

    /**
     * 未认证异常
     * @param message
     * @return
     * @param <T>
     */
    public static <T> R<T> unauthorized(String message) {
        return fail(401, message);
    }
    //拒接访问
    public static <T> R<T> forbidden(String message) {
        return fail(403, message);
    }
}