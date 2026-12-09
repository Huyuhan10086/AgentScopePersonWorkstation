package com.woniuxy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.types.Expiration;

@SpringBootTest
class AgentScopePersonWorkstationApplicationTests {
    @Autowired
    RedisTemplate redisTemplate;
    @Test
    void contextLoads() {
        redisTemplate.opsForValue().set("email:12322233@qq.com","asdfa", Expiration.seconds(300));
        redisTemplate.opsForSet().add("tags","java", "redis", "spring");
        redisTemplate.opsForHash().put("user:1001","name","张三");
        redisTemplate.opsForList().rightPush("list:msg", "hello");
        redisTemplate.opsForZSet().add("jack","lisi",90.0);

    }
    @Test
    void get(){
        Object o=redisTemplate.opsForValue().get("email:12322233@qq.com");
        System.out.println(o);
    }

    @Test
    void getset(){
        Object o=redisTemplate.opsForSet().members("tags");
        System.out.println(o);
    }

    @Test
    void getHush(){
        Object o=redisTemplate.opsForHash().get("user:1001","name");
        System.out.println(o);
    }

    @Test
    void getList() {
        Object o = redisTemplate.opsForList().range("list:msg", 0, -1);
        System.out.println(o);
    }
    @Test
    void getSet() {
        Object o = redisTemplate.opsForZSet().score("jack","lisi",90.0);
        System.out.println(o);
    }


}
