package com.woniuxy.service.impl;

import com.woniuxy.entity.dto.ChatDTO;
import com.woniuxy.service.AgentService;
import com.woniuxy.utils.UserContent;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.agent.RuntimeContext;
import io.agentscope.core.state.AgentStateStore;
import io.agentscope.core.state.InMemoryAgentStateStore;
import io.agentscope.core.tool.Toolkit;
import io.agentscope.extensions.redis.state.RedisAgentStateStore;
import io.lettuce.core.RedisURI;
import io.lettuce.core.cluster.RedisClusterClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.nio.charset.Charset;


@Service
public class AgentServiceImpl implements AgentService {

    ReActAgent agent;

    public AgentServiceImpl(ReActAgent askAgent) {
        this.agent = askAgent;
    }

    @Override
    public Flux<?> chat(ChatDTO chatDTO) {
        RuntimeContext ctx = RuntimeContext.builder()
                .userId(UserContent.getUserIdHolder()+"")  //配置了用户id，可以区分当前使用Agent的用户
                .sessionId(chatDTO.getRequestId()) //会话id，面试房间的UUID，配置到这里，每一个房间都是独立的会话。
                .build();

        //为什么不需要.block?或者subscribe订阅？？ SpringMVC再响应Flux的时候，底层自动帮你订阅。
        //携带了 请求上下文
        return agent.streamEvents(chatDTO.getText(),ctx);
    }
}
