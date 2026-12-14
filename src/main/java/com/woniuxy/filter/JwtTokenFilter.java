package com.woniuxy.filter;

import com.woniuxy.exceptions.GlobalException;
import com.woniuxy.utils.JWTproperties;
import com.woniuxy.utils.JwtUtils;
import com.woniuxy.utils.enums.TokenEnum;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Map;


@Component
@RequiredArgsConstructor
public class JwtTokenFilter extends OncePerRequestFilter {
    private final JwtUtils jwtUtils;
    private final RedisTemplate<String,Object> redisTemplate;
    private final JWTproperties jwTproperties;

    /** 认证白名单：这些接口不需要登录 */
    private static final List<String> WHITELIST = List.of(
            "/auth/login", "/auth/register", "/auth/captcha", "/auth/refresh", "/error", "/api/health","/agent/chat"
    );
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // ============ 1. 跨域处理 ============
        String origin = request.getHeader("Origin");
        response.setHeader("Access-Control-Allow-Origin", StringUtils.hasText(origin) ? origin : "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Authorization, Content-Type, Accept");
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Max-Age", "3600");
        // 预检请求直接放行: 前端发送一个请求，其实一般都会请求2次，第一次就是option的请求。
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return;
        }
        // ============ 2. 白名单直接放行 ============
        if (isWhitelist(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        // ============ 3. 解析 refreshToken，存入 request 属性 ============
        String refreshToken = extractToken(request);
        // 这个就是所有的 field和value ：field ：jwt ，userid，username
        assert refreshToken != null;
        Map<Object, Object> accessTokenObj = redisTemplate.opsForHash().entries(refreshToken);
        if (accessTokenObj == null) {
            //说明刷新token都过期了。
            throw GlobalException.unauthorized();
        }else {
            //额外再加一点数据，拼接一下 request的额外属性，把userid和username传给拦截器
            long userid = Long.parseLong(accessTokenObj.get("userid")+"");
            String username = accessTokenObj.get("username") + "";
            request.setAttribute("userid", userid);
            request.setAttribute("username", username);
            // 进入这里，就表示，刷新token没有过期，jwt还不确定 30分钟~1小时
            String accessToken = accessTokenObj.get("jwt")+"";
            if (jwtUtils.verify(accessToken).equals(TokenEnum.TOKEN_EXPIRE)){
                // 这个异常表示，返回的是 TOKEN过期，但是刷新token还在
                // 重新生成token，更新redis数据
                String newAccessToken = jwtUtils.createAccessToken(userid,username);
                //更新jwt的token，再次续期
                redisTemplate.opsForHash().put(refreshToken,"jwt",newAccessToken);
                redisTemplate.expire(refreshToken, Expiration.seconds(jwTproperties.getRefreshExpire()));
                //放行进入下一个过滤器
                filterChain.doFilter(request,response);
                return;
            }else if(jwtUtils.verify(accessToken).equals(TokenEnum.TOKEN_BAD)){
                //表示 ，JWT被串改 这里基本不可能被篡改
            }else{
                // JWT还没过期正常的使用
                filterChain.doFilter(request,response);
                return;
            }
        }
    }
    /** 从请求头取 Bearer token */
    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

    private boolean isWhitelist(String uri) {
        return WHITELIST.contains(uri);
    }
}
