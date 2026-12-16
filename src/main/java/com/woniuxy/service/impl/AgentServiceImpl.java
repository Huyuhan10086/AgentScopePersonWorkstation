package com.woniuxy.service.impl;

import com.woniuxy.entity.dto.ChatDTO;
import com.woniuxy.service.AgentService;
import com.woniuxy.utils.UserContent;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.agent.RuntimeContext;
import io.agentscope.core.event.ConfirmResult;
import io.agentscope.core.event.RequireUserConfirmEvent;
import io.agentscope.core.message.*;
import io.agentscope.core.state.AgentState;
import io.agentscope.core.state.AgentStateStore;
import io.agentscope.core.state.InMemoryAgentStateStore;
import io.agentscope.core.tool.Toolkit;
import io.agentscope.core.util.MessageUtils;
import io.agentscope.extensions.redis.state.RedisAgentStateStore;
import io.lettuce.core.RedisURI;
import io.lettuce.core.cluster.RedisClusterClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.nio.charset.Charset;
import java.util.List;
import java.util.Map;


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
        // 一旦是人工介入选项
        if(chatDTO.getApproved() != null) {
            // agentState，就是前端状态机，缓存，存储了聊天上下文
            AgentState agentState = agent.getAgentState(ctx);
            List<Msg> messages = agentState.getContext();
            //AgentScope常用的消息处理工具！
//            Msg result = MessageUtils.lastAssistantMessage(messages); //取出聊天上下文最后一条AI回复消息
//            List<ContentBlock> content = result.getContent();
//            // 搞定content
//            List<ToolUseBlock> askingTools = content.stream()
//                    .filter(b -> b instanceof ToolUseBlock) //过滤ToolUserBlock类型 【待确认的工具类型】
//                    .map(ToolUseBlock.class::cast) // 类型强转 ToolUseBlock
//                    .filter(t -> t.getState() == ToolCallState.ASKING) //过滤出等待ASKING状态的工具
//                    .toList();
            // extractPendingToolCalls 就是消息列表中，所有的关于工具的方法【包含，已经确认了的工具，和等待用户确认的工具】
            List<ToolUseBlock> askingTools = MessageUtils.extractPendingToolCalls(messages, agent.getName());
//                    .stream()
//                    .filter(t -> t.getState() == ToolCallState.ASKING) //过滤出等待ASKING状态的工具;
//                    .toList();
            boolean approved = chatDTO.getApproved().booleanValue();
            //根据跑通的测试类，完成人工介入放行或者拒绝
            List<ConfirmResult> confirmResults =
                    askingTools.stream()
                            .map(t -> new ConfirmResult(approved, t))
                            .toList();
            Msg resumeMsg = Msg.builder()
                    .name("user")
                    .role(MsgRole.USER)
                    .textContent(approved ? "允许调用工具" : "拒绝执行该工具")
                    .metadata(Map.of(Msg.METADATA_CONFIRM_RESULTS, confirmResults))
                    .build();
            return agent.streamEvents(List.of(resumeMsg),ctx);
        }
        //为什么不需要.block?或者subscribe订阅？？ SpringMVC再响应Flux的时候，底层自动帮你订阅。
        //携带了 请求上下文
        return agent.streamEvents(chatDTO.getText(),ctx);
    }
}