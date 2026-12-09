package com.woniuxy.entity.vo;


import lombok.Builder;
import lombok.Data;


@Data
@Builder
public class AuthTokenVO {
    private String accessToken;
    private String refreshToken;
    private UserInfoVO userInfo;
}
