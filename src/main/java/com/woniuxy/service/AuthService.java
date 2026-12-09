package com.woniuxy.service;

import com.woniuxy.entity.dto.CaptchaDTO;
import com.woniuxy.entity.dto.LoginDTO;
import com.woniuxy.entity.dto.RegisterDTO;
import com.woniuxy.entity.vo.AuthTokenVO;
import com.woniuxy.entity.vo.UserInfoVO;

public interface AuthService {
    String sendEmail(CaptchaDTO captchaDTO);

    UserInfoVO register(RegisterDTO registerDTO);

    AuthTokenVO login(LoginDTO loginDTO);
}
