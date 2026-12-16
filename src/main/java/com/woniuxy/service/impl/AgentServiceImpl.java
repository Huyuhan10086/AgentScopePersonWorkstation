package com.woniuxy.service.impl;

import com.woniuxy.entity.dto.ChatDTO;
import com.woniuxy.service.AgentService;
import com.woniuxy.tools.ChooseQuestionTool;
import com.woniuxy.utils.UserContent;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.agent.RuntimeContext;
import io.agentscope.core.event.*;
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
import java.util.List;
import java.util.Map;

@Service
public class AgentServiceImpl implements AgentService {

    ReActAgent agent;
    // 2阶段实体类 题目表的实体类
    private record QuestionOption(Long id, String title) {}
    // 后期换成 2阶段 数据库的数据
    private final List<QuestionOption> options = List.of(
            new QuestionOption(101L, "ArrayList 什么时候扩容？"),
            new QuestionOption(102L, "HashMap 如何处理哈希冲突？"),
            new QuestionOption(103L, "接口和抽象类有哪些区别？"),
            new QuestionOption(104L, "线程池的核心线程数和最大线程数有什么区别？"),
            new QuestionOption(105L, "什么是事务隔离级别？"));
    public AgentServiceImpl(ReActAgent askAgent) {
        this.agent = askAgent;
    }

    @Override
    public Flux<?> chat(ChatDTO chatDTO) {
        RuntimeContext ctx = RuntimeContext.builder()
                .userId(UserContent.getUserIdHolder()+"")  //配置了用户id，可以区分当前使用Agent的用户
                .sessionId(chatDTO.getRequestId()) //会话id，面试房间的UUID，配置到这里，每一个房间都是独立的会话。
                .build();
        // 一旦是人工介入选择，true还是false
        if(chatDTO.getApproved() != null) {
            return getAgentEventFlux(chatDTO, ctx);
        }
        // 后续前端发来了序号，选中的任务序号的处理逻辑
        if(chatDTO.getSelectedIds() != null){
            System.out.println("后续用户选择的选项的处理逻辑");
        }
        //为什么不需要.block?或者subscribe订阅？？ SpringMVC再响应Flux的时候，底层自动帮你订阅。
        //携带了 请求上下文
        // 处理逻辑在这里，说明是第一次请求，无人工介入！
        return agent.streamEvents(chatDTO.getText(),ctx)
                .map(event ->{
//                    event.getType()  枚举type不适合处理，但是用法类似type的判断
                    if(event instanceof RequireExternalExecutionEvent executionEvent){
                        if(executionEvent.getSource() == null){
                            // 工具执行对象： 执行ChooseQuestionTool 工具
                            List<ToolUseBlock> toolCalls = executionEvent.getToolCalls();
                            // 拿到AI要执行的工具，判断是否是我们的 额外工具
                            boolean flag = toolCalls.stream().anyMatch(tool -> ChooseQuestionTool.TOOL_NAME.equals(tool.getName()));
                            if (flag){
                                //就要返回我们自己封装的 题库内容 key是前端限制的 options 数据库查询出来的数据
                                return Map.of("type", "QUESTION_OPTIONS", "options", options);
                            }
                        }

                    }
                    // 正常的请求走这里，如果想要AI回复非正常的ai数据，比如额外的 地图信息，题库信息，就走上面
                    return event;
                }); //转换类型
    }

    private Flux<AgentEvent> getAgentEventFlux(ChatDTO chatDTO, RuntimeContext ctx) {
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
        return agent.streamEvents(List.of(resumeMsg), ctx);
    }
}
