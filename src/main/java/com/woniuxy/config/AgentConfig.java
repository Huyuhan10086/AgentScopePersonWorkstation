package com.woniuxy.config;

import com.woniuxy.tools.ChooseQuestionTool;
import com.woniuxy.utils.juhe.WeatherGet;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.permission.*;
import io.agentscope.core.skill.repository.FileSystemSkillRepository;
import io.agentscope.core.state.AgentStateStore;
import io.agentscope.core.tool.Toolkit;
import io.agentscope.extensions.redis.state.RedisAgentStateStore;
import io.lettuce.core.AbstractRedisClient;
import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.cluster.RedisClusterClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import redis.clients.jedis.json.Path;

import java.nio.file.Paths;
import java.util.List;


@Configuration
public class AgentConfig {
    //最终需要的是ReActAgent 先写这个，缺什么再补
    @Bean
    public ReActAgent askAgent(AgentStateStore redisStateStore){
        WeatherGet weatherGet = new WeatherGet();
        Toolkit toolkit = new Toolkit();
        // 注册你的工具类
        toolkit.registerTool(weatherGet); //注册工具
        toolkit.registerAgentTool(new ChooseQuestionTool()); //注册工具
        //权限配置的抽取，不是最终版
        PermissionContextState permissionContextState = PermissionContextState.builder()
                .mode(PermissionMode.DEFAULT) //权限模式： 自动放行工作空间的操作【信任空间】
                .addAskRule("getWeather", new PermissionRule(
                        "getWeather", "是否允许访问外部api",
                        PermissionBehavior.ASK, "userSettings"
                )) //不需要去记忆
//                        .addAllowRule()
//                        .addDenyRule()
                .addWorkingDirectory("root",
                        new AdditionalWorkingDirectory(
                                "D:\\java125\\java125-master\\java125-master\\后端代码\\AgentScopePersonWorkstation\\src\\main\\resources",
                                "userSettings"
                        )) //工作空间:
                .build();
        return ReActAgent.builder()
                .name("my_agent")
                .sysPrompt("""
                        当学生要求先挑题再练习时，只调用一次 chooseQuestion工具，传入面试题目等待选择 userChoise 题目id。
                        等工具返回后，只根据学生选中的题目追问，每题一次，标明原题编号。
                        每道追问增加一个具体场景或限制条件，不要照抄原题，也不要给答案。
                        如果结果是空数组，回复“已取消本轮选题”，结束本轮。
                        收到选题结果后不要再次调用 chooseQuestion。
                        查询天气时调用 getWeather。
                        """)
                // 由 ModelRegistry 解析；自动读取 DASHSCOPE_API_KEY
                // 切换其他厂商时改成 "openai:gpt-5.5" / "anthropic:claude-sonnet-4-5"
                // / "deepseek:deepseek-v4-flash" / "gemini:gemini-2.0-flash" / "ollama:llama3" 即可。
                .model("dashscope:qwen-plus")
                .stateStore(redisStateStore)
                .toolkit(toolkit)  //配置工具的配置
                .permissionContext(permissionContextState)
                //下面的skill，给的是父目录skills，skills/interview-score/SKILL.md
                // 第二个参数writeable，false 表示agent不能自动修改skill,true，ai可以自行升级修改skill
                .skillRepositories(List.of(new FileSystemSkillRepository(Paths.get("D:\\java125\\java125-master\\java125-master\\后端代码\\AgentScopePersonWorkstation\\src\\main\\resources\\interview-scoring-evaluation"),false)))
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
        String hostName = lettuceConnectionFactory.getHostName();
        String password = lettuceConnectionFactory.getPassword();
        int port = lettuceConnectionFactory.getPort();

        // 根据AgentScope官网配置:上面代码，就是替换下方写死的这种，配置方案。 有了连接工厂，就不用@Value自己去取yml的值
        RedisURI redisURI = RedisURI.create("redis://"+hostName+":"+port); // ip port不准写死！
        redisURI.setAuthentication(password.toCharArray());
        RedisClusterClient clusterClient = RedisClusterClient.create(
                redisURI
        );
        //getNativeClient ,返回的是 抽象类，是目标类的父类。  这个getNativeClient方法，就等同于上面的所有代码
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
