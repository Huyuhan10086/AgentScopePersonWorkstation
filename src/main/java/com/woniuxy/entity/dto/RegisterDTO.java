package com.woniuxy.entity.dto;

import cn.hutool.crypto.digest.BCrypt;
import com.woniuxy.entity.UserPO;
import com.woniuxy.utils.SecurityUtils;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;

@Data
public class RegisterDTO {
    private String username;
    private String password;
    private String email;
    private String code;
    public static UserPO dto2Po(RegisterDTO registerDTO){
        return UserPO.builder()
                .username(registerDTO.getUsername())
                .email(registerDTO.getEmail())
                .password(SecurityUtils.passwordEncoder.encode(registerDTO.getPassword()))
                .build();
    }
}
