package com.woniuxy.utils;

public class UserContent {
    // 定义了2个ThreadLocal 分别存储 userid和username
    private static final ThreadLocal<Long> userIdHolder = new ThreadLocal<>();
    private static final ThreadLocal<String> usernameHolder = new ThreadLocal<>();

    public static void setUserIdHolder(Long userId){
        userIdHolder.set(userId);
    }
    public static void setUsernameHolder(String username){
        usernameHolder.set(username);
    }
    public static Long getUserIdHolder(){
        return userIdHolder.get();
    }
    public static String getUsernameHolder(){
        return usernameHolder.get();
    }


    public static void clear(){
        userIdHolder.remove();
        usernameHolder.remove();
    }
}
