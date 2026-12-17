package com.woniuxy.service.impl;

import cn.hutool.json.JSONNull;
import cn.hutool.json.JSONUtil;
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
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.nio.charset.Charset;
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
    public Flux<?> chat(ChatDTO chatDTO) throws IllegalAccessException {
        RuntimeContext ctx = RuntimeContext.builder()
                .userId(UserContent.getUserIdHolder()+"")  //配置了用户id，可以区分当前使用Agent的用户
                .sessionId(chatDTO.getRequestId()) //会话id，面试房间的UUID，配置到这里，每一个房间都是独立的会话。
                .build();
        // agentState，就是前端状态机，缓存，存储了聊天上下文
        AgentState agentState = agent.getAgentState(ctx);
        List<Msg> messages = agentState.getContext();
        List<ToolUseBlock> askingTools = MessageUtils.extractPendingToolCalls(messages, agent.getName());
        Msg input;
        // 一旦是人工介入选择，true还是false
        if(chatDTO.getApproved() != null) {
            input = getAgentEventFlux(chatDTO, askingTools);
        }
        // 后续前端发来了序号，选中的任务序号的处理逻辑。  自定义人工介入的工具集返回消息
        else if(chatDTO.getSelectedIds() != null){
            input = getToolOutput(chatDTO, askingTools);
        }
        //为什么不需要.block?或者subscribe订阅？？ SpringMVC再响应Flux的时候，底层自动帮你订阅。
        //携带了 请求上下文
        // 处理逻辑在这里，说明是第一次请求，无人工介入！
        else{
            //非工具调用:普通聊天
            input = new UserMessage(chatDTO.getText());
        }
        return agent.streamEvents(input,ctx)
                .map(event ->{
//                    event.getType()  枚举type不适合处理，但是用法类似type的判断
                    if(event instanceof RequireExternalExecutionEvent executionEvent
                            && executionEvent.getSource() == null
                            && executionEvent.getToolCalls().stream()
                            .anyMatch(tool -> ChooseQuestionTool.TOOL_NAME.equals(tool.getName()))){
                        //就要返回我们自己封装的 题库内容 key是前端限制的 options 数据库查询出来的数据
                        return Map.of("type", "QUESTION_OPTIONS", "options", options);
                    }else {
                        // 正常的请求走这里，如果想要AI回复非正常的ai数据，比如额外的 地图信息，题库信息，就走上面
                        return event;
                    }
                }); //转换类型
    }

    private @NonNull Msg getToolOutput(ChatDTO chatDTO, List<ToolUseBlock> askingTools) throws IllegalAccessException {
        Msg input;
        //拿到List，只有id
        List<Long> selectedIds = chatDTO.getSelectedIds();
        // 通过id拿到缓存数据（redis中存储的 本次工具使用的list上下文，options 题库 应该早就缓存起来了）
        List<QuestionOption> chooseQuestionList = options.stream() //option是从缓存中取出来的
                .filter(questionOption -> selectedIds.contains(questionOption.id)) //包含关系过滤
                .toList();

        //使用List<ToolUseBlock> 找到我们的
        ToolUseBlock toolInfo = askingTools.stream()
                .filter(tool -> ChooseQuestionTool.TOOL_NAME.equals(tool.getName()))//过滤出自定义的消息工具
                .filter(tool -> tool.getState() != ToolCallState.ASKING)
                .findFirst()
                .orElseThrow(() -> new IllegalAccessException("当前没有待选择的任务工具被调用"));

        //提交给AI，作为工具返回结果消息，提交【参考messages消息列表截图 看笔记】
        input =new ToolResultMessage(toolInfo.getId(),toolInfo.getName(), JSONUtil.toJsonStr(chooseQuestionList)); //封装我们的选中的内容作为工具的返回。
        return input;
    }

    private Msg getAgentEventFlux(ChatDTO chatDTO,List<ToolUseBlock> askingTools) {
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
        return resumeMsg;
    }
}
