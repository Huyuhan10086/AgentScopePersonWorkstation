package com.woniuxy.utils;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@Component
@Data
@ConfigurationProperties(prefix = "woniu.auth.jwt")
public class JWTproperties {
    //用来JWT前面加密HS256的密钥
    private String secret;
    // accessToken的过期时间  单位 s  可以给默认值，否则就去yml读取
    private long accessExpire=1800;
    // refreshToken 默认有效期为 7 天，单位为秒
    private long refreshExpire = 604800;
}
