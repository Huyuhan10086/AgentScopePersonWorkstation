package com.woniuxy.controller;

import com.woniuxy.entity.dto.CaptchaDTO;
import com.woniuxy.entity.dto.LoginDTO;
import com.woniuxy.entity.dto.RegisterDTO;
import com.woniuxy.entity.vo.AuthTokenVO;
import com.woniuxy.entity.vo.UserInfoVO;
import com.woniuxy.service.AuthService;
import com.woniuxy.utils.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("auth")
@RequiredArgsConstructor //自动构造注入
public class AuthController {
    private final AuthService authService;


    @PostMapping("/captcha")
    public R<String> sendEmail(@RequestBody CaptchaDTO captchaDTO){
        return R.success(authService.sendEmail(captchaDTO));
    }
    @PostMapping("/register")
    public R<UserInfoVO> registerUser(@RequestBody RegisterDTO registerDTO){
        return R.success(authService.register(registerDTO));
    }
    @PostMapping("/login")
    public R<AuthTokenVO> registerUser(@RequestBody LoginDTO loginDTO){
        return R.success(authService.login(loginDTO));
    }
}
