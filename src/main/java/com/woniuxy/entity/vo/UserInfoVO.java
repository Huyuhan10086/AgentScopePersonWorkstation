package com.woniuxy.entity.vo;

import com.woniuxy.entity.UserPO;
import lombok.Builder;
import lombok.Data;


@Data
@Builder
public class UserInfoVO {
    private Long id;
    private String nickname;
    private String email;
    private Integer age;

    public static UserInfoVO po2Vo(UserPO user) {
        return UserInfoVO.builder()
                .id(user.getId())
                .nickname(user.getNickname())
                .email(user.getEmail())
                .age(user.getAge())
                .build();
    }
}
