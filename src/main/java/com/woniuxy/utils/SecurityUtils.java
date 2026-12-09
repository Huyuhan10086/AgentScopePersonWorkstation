package com.woniuxy.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;


public class SecurityUtils {
    public static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);
}
