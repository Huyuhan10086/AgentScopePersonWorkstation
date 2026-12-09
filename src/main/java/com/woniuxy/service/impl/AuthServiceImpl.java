package com.woniuxy.service.impl;

import ch.qos.logback.core.util.MD5Util;
import cn.hutool.core.util.HashUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.woniuxy.entity.UserPO;
import com.woniuxy.entity.dto.CaptchaDTO;
import com.woniuxy.entity.dto.LoginDTO;
import com.woniuxy.entity.dto.RegisterDTO;
import com.woniuxy.entity.vo.AuthTokenVO;
import com.woniuxy.entity.vo.UserInfoVO;
import com.woniuxy.mapper.UserMapper;
import com.woniuxy.service.AuthService;
import com.woniuxy.utils.JwtUtils;
import com.woniuxy.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.util.EncodingUtils;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static cn.hutool.crypto.digest.BCrypt.hashpw;


@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final BCryptPasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final UserMapper userMapper;
    private final JwtUtils jwtUtils;
    private final RedisTemplate redisTemplate;
    @Value("${spring.mail.username}")
    private String fromMail;
    private int TIME = 5;

    @Override
    public String sendEmail(CaptchaDTO captchaDTO) {
        // 如果账号存在，不需要走后续流程
        Optional<UserPO> oneByEmail = userMapper.findOneByEmail(captchaDTO.getEmail());
        // 判断是否有数据，如果有数据 true
        if (oneByEmail.isPresent()){
            //不合适：黑客可以快速利用这个方式，判断你系统有什么账号……
            throw new RuntimeException("账号已存在");
        }
        // 封装一个CODE的生成代码
        String code = RandomUtil.randomString(4);
        SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
        simpleMailMessage.setFrom(fromMail); //发送的邮件
        simpleMailMessage.setTo(captchaDTO.getEmail());
        simpleMailMessage.setSubject("蜗牛学苑学习助手平台");
        simpleMailMessage.setText("验证码："+code+";请在"+TIME+"分钟内，进行验证。");
        // 发之前存储 ，存入并设置过期时间
        redisTemplate.opsForValue().set("captcha:" + captchaDTO.getEmail(), code, Expiration.seconds(TIME * 60L));
        mailSender.send(simpleMailMessage);
        return "发送成功";
    }

    /**
     * 注册方法
     * @param registerDTO
     * @return
     */
    @Override
    public UserInfoVO register(RegisterDTO registerDTO) {
        //调用工具类，进行DTO--->PO的动作
        UserPO userPO = new RegisterDTO().dto2Po(registerDTO);
        //save之前，要先校验验证码。null.toString()，空指针异常，验证码超过5min就会为null
        String code= Objects.requireNonNull(redisTemplate.opsForValue().get("captcha:" + registerDTO.getEmail())).toString();
        //如果验证码相同
        if (registerDTO.getCode().equals(code)) {
            //返回值，存入的数据，额外新增一个id放里面，把主键id返回出来
            UserPO save = userMapper.save(userPO);
            return UserInfoVO.po2Vo(save);
        }else{
            throw new RuntimeException("注册失败");
        }
        //入库成功:redis删掉验证码
    }

    @Override
    public AuthTokenVO login(LoginDTO loginDTO) {
        //1.DTO想要进行登录，先通过账号（有可能是账号，有可能是邮箱），去数据库找数据，不用带密码
        //where username = ?1 or email = ?2;
        Optional<UserPO>  user= userMapper.findOneByUsernameOrEmail(loginDTO.getAccount(),loginDTO.getAccount());
        //2.数据库的账号如果存在，使用密码，进行比较 DTO的密码，同样的方式再次加密，和数据库返回的密码比较
        if (user.isPresent()) {
            UserPO userinfo = user.get();
            //3.如果密码没问题，生成双Token，认证Token一个是刷新Token（无感刷新，不用频繁） 集合Redis来实现
            if (SecurityUtils.passwordEncoder.matches(loginDTO.getPassword(),userinfo.getPassword())){
                //表示登录成功：生成token并返回数据
                String accessToken = jwtUtils.createAccessToken(userinfo.getId(), userinfo.getUsername());
                String refreshToken = jwtUtils.createRefreshToken(userinfo.getId(), userinfo.getUsername(), accessToken);
                return AuthTokenVO.builder()
                        .accessToken(accessToken)
                        .refreshToken(refreshToken)
                        .userInfo(UserInfoVO.po2Vo(userinfo)) //密码隐藏，转换下，返回前端用的VO
                        .build();
            }else {
                throw new RuntimeException("账号或者密码错误！");
            }
            //3.2 怎么实现，再说呗。
            // - JWT必须要添加过期时间的，比如30min过期。
            // - 刷新Token，UUID生成也行，刷新token作为key，存入redis中【结构：Hash】，value存储JWT，再存一个用户userinfo信息。但是过期时间要长于JWT，比如1小时。
            // - 如果30分钟内，用户再访问后台，JWT没有过期，不做刷新操作。
            // - 如果是30分钟到1个小时之间，用户访问后台，JWT自动过期，但是刷新token还在。 去redis中，判断刷新token是否还在？取出里面的 用户userinfo信息。
            // - userinfo中，基于存入的id和username，重新生成新的jwt，更新redis和放行，进入后台。
            // - 超过1小时未操作页面，重新登录。【这里的1小时，可以延长！】
            //4.登录成功返回VO
        }else{
            throw new RuntimeException("请先注册！");
        }
    }
}
