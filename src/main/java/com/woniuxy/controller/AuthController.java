package com.woniuxy.controller;

import com.woniuxy.anno.PermCheck;
import com.woniuxy.anno.ScoreCheck;
import com.woniuxy.entity.dto.CaptchaDTO;
import com.woniuxy.entity.dto.LoginDTO;
import com.woniuxy.entity.dto.RegisterDTO;
import com.woniuxy.entity.vo.AuthTokenVO;
import com.woniuxy.service.AuthService;
import com.woniuxy.utils.R;
import com.woniuxy.entity.vo.UserInfoVO;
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

    /**
     * 根据前端响应
     * @param captchaDTO
     * @return message=ref("") 前端要求响应字符串
     */
    @PostMapping("/captcha")
    public R<String> sendEmail(@RequestBody CaptchaDTO captchaDTO){
        return R.success(authService.sendEmail(captchaDTO));
    }

    @PostMapping("/register")
    public R<UserInfoVO> registerUser(@RequestBody RegisterDTO registerDTO){
        return R.success(authService.register(registerDTO));
    }
    @PostMapping("/login")
    @PermCheck(name = "login::any")
    public R<AuthTokenVO> loginUser(@RequestBody LoginDTO loginDTO){
        return R.success(authService.login(loginDTO));
    }
    @ScoreCheck(score = 30)
    @PostMapping("/score")
    public R<String> scoreWork() {
        return R.success("执行成功");
    }
}
