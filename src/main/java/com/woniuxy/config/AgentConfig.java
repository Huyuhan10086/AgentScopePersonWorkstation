package com.woniuxy.config;

import com.woniuxy.utils.juhe.WeatherGet;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.permission.PermissionBehavior;
import io.agentscope.core.permission.PermissionContextState;
import io.agentscope.core.permission.PermissionMode;
import io.agentscope.core.permission.PermissionRule;
import io.agentscope.core.state.AgentStateStore;
import io.agentscope.core.tool.Toolkit;
import io.agentscope.extensions.redis.state.RedisAgentStateStore;
import io.lettuce.core.AbstractRedisClient;
import io.lettuce.core.RedisClient;
import io.lettuce.core.cluster.RedisClusterClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;

import java.lang.reflect.Method;


@Configuration
public class AgentConfig {

    //最终需要的是ReActAgent 先写这个，缺什么再补
    //最终需要的是ReActAgent 先写这个，缺什么再补
    @Bean
    public ReActAgent askAgent(AgentStateStore redisStateStore){
//        Class<?> aClass = Class.forName("com.woniuxy.utils.juhe.WeatherGet");
//        Object weatherGet = aClass.getDeclaredConstructor().newInstance();
//        Method weather = aClass.getMethod("weather", String.class);
//        weather.invoke(weatherGet, "成都");
        WeatherGet weatherGet = new WeatherGet();
        Toolkit toolkit = new Toolkit();
        // 注册你的工具类
        toolkit.registerTool(weatherGet); //注册工具
        PermissionContextState permissionContextState = PermissionContextState.builder()
                .mode(PermissionMode.ACCEPT_EDITS)
            .addAskRule("getWeather", new PermissionRule(
                "getWeather", "是否允许访问外部api",
                PermissionBehavior.ASK, "userSettings"
        )).build();
        return ReActAgent.builder()
                .name("my_agent")
                .sysPrompt("你是一个有帮助的助手。")
                // 由 ModelRegistry 解析；自动读取 DASHSCOPE_API_KEY
                // 切换其他厂商时改成 "openai:gpt-5.5" / "anthropic:claude-sonnet-4-5"
                // / "deepseek:deepseek-v4-flash" / "gemini:gemini-2.0-flash" / "ollama:llama3" 即可。
                .model("dashscope:qwen-plus")
                .stateStore(redisStateStore)
                .toolkit(toolkit)  //配置工具的配置
                .permissionContext(permissionContextState)
                .build();
    }

    /**
     * 把两个不同的配置,写到一起,一个判断即可兼容 开发模式下的单机redis和上线后的集群redis!
     * @param lettuceConnectionFactory
     * @return
     * @throws IllegalAccessException
     */
    @Bean
    public AgentStateStore redisStateStore(LettuceConnectionFactory lettuceConnectionFactory) throws IllegalAccessException {
        // 子类实现。 LettuceConnectionFactory 这个连接工厂，自动会包含集群的url地址，密码，通过这个工厂创建的连接，自动可以使用密码连接Redis集群。
        AbstractRedisClient nativeClient = lettuceConnectionFactory.getNativeClient();
        if(nativeClient instanceof RedisClusterClient redisClusterClient){
            return RedisAgentStateStore.builder()
                    .lettuceClusterClient(redisClusterClient) //集群才走这里
                    .keyLayoutVersion(RedisAgentStateStore.KeyLayoutVersion.V1)
                    .build();
        }
        // 这个如果你用的是单机redis，就返回的是这个内容。
        else if(nativeClient instanceof RedisClient redisClient){
            return RedisAgentStateStore.builder()
                    .lettuceClient(redisClient) // 单机的redisClient
                    .keyLayoutVersion(RedisAgentStateStore.KeyLayoutVersion.V1)
                    .build();
        }else {
            throw new IllegalAccessException("注入的redis客户端有问题");
        }
    }
}
