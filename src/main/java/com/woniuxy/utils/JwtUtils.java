package com.woniuxy.utils;


import cn.hutool.core.lang.UUID;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.woniuxy.utils.enums.TokenEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.stereotype.Component;

import java.util.Date;


@Component
@RequiredArgsConstructor
public class JwtUtils {
    private final JWTproperties jwtProperties;
    private final RedisTemplate redisTemplate;
    /** token 类型：访问令牌 */
    public static final String TYPE_ACCESS = "access";
    /** token 类型：刷新令牌 */
    public static final String TYPE_REFRESH = "refresh";
    public static final String ISSUER = "woniuxy";

    /** 生成 accessToken */
    public String createAccessToken(Long userId, String username) {
        return createToken(userId, username, TYPE_ACCESS, jwtProperties.getAccessExpire());
    }

    /** 生成 refreshToken */
    public String createRefreshToken(Long userId, String username,String accessToken) {
        return createToken(userId, username, accessToken, jwtProperties.getRefreshExpire());
    }

    /**
     *  生成令牌
     * @param userId
     * @param username
     * @param type 如果是access，就是生成token，否则就是传入一个jwt进来
     * @param expireSeconds
     * @return
     */
    private String createToken(Long userId, String username, String type, long expireSeconds) {
        if ("access".equals(type)) {
            Date now = new Date();        //创建签名算法对象
            Algorithm algorithm = Algorithm.HMAC256(jwtProperties.getSecret()); //算法
            return JWT.create()
                    .withIssuer(ISSUER) //签发人
                    .withIssuedAt(now)  //签发时间
                    .withExpiresAt(new Date(now.getTime() + expireSeconds)) //过期时间，可由redis来控制
                    .withClaim("username", username) //保存身份标识
                    .withClaim("userId", userId)
                    .sign(algorithm);
        }else {
            //生成刷新token uuid的方案： 存入到redis中：
            UUID uuid = UUID.randomUUID();
            redisTemplate.opsForHash().put(uuid.toString(),"jwt",type);
            redisTemplate.opsForHash().put(uuid.toString(),"userid",userId);
            redisTemplate.opsForHash().put(uuid.toString(),"username",username);
            redisTemplate.expire(uuid.toString(), Expiration.seconds(expireSeconds));
            return uuid.toString();
        }
    }

    /**
     * 解析 token（签名错误、过期都会抛 JwtException）
     */
    /**    验证token     */
    public TokenEnum verify(String token){
        try {
            //签名算法
            Algorithm algorithm = Algorithm.HMAC256(jwtProperties.getSecret()); //算法
            JWTVerifier verifier = JWT.require(algorithm)
                    .withIssuer(ISSUER)
                    .build();
            verifier.verify(token);
            return TokenEnum.TOKEN_SUCCESS;
        } catch (TokenExpiredException ex){
            return TokenEnum.TOKEN_EXPIRE;
            //ex.printStackTrace();
        } catch (Exception e) {
            return TokenEnum.TOKEN_BAD;
        }
    }

    /**   从token获取uname     */
    public static String getUsername(String token){
        try{
            return JWT.decode(token).getClaim("username").asString();
        }catch(Exception ex){
            ex.printStackTrace();
        }
        return "";
    }
    /**   从token获取uname     */
    public static Long getUserId(String token){
        try{
            return JWT.decode(token).getClaim("userId").asLong();
        }catch(Exception ex){
            ex.printStackTrace();
        }
        return null;
    }
}