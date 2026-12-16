package com.woniuxy;

import com.woniuxy.utils.juhe.WeatherGet;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.agent.RuntimeContext;
import io.agentscope.core.event.*;
import io.agentscope.core.message.*;
import io.agentscope.core.permission.*;
import io.agentscope.core.state.AgentState;
import io.agentscope.core.state.InMemoryAgentStateStore;
import io.agentscope.core.tool.Toolkit;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.Scanner;


public class AgentTest {
    public static final PermissionContextState permCtx =
            PermissionContextState.builder()
                    .mode(PermissionMode.ACCEPT_EDITS) //权限模式： 自动放行工作空间的操作【信任空间】
                    .addAskRule("getWeather", new PermissionRule(
                            "getWeather", "是否允许访问外部api",
                            PermissionBehavior.ASK, "userSettings"
                    )) //不需要去记忆
//                        .addAllowRule()
//                        .addDenyRule()
                    .addWorkingDirectory("root",
                            new AdditionalWorkingDirectory(
                                    "D:\\Desktop\\125期\\AgentScopePersonWorkstation\\workspace",
                                    "userSettings"
                            )) //工作空间:
                    .build();

    public static final ReActAgent.Builder AGENT_BUILDER = ReActAgent.builder()
            .name("my_agent")
            .sysPrompt("你是一个有帮助的助手。")
            // 由 ModelRegistry 解析；自动读取 DASHSCOPE_API_KEY
            // 切换其他厂商时改成 "openai:gpt-5.5" / "anthropic:claude-sonnet-4-5"
            // / "deepseek:deepseek-v4-flash" / "gemini:gemini-2.0-flash" / "ollama:llama3" 即可。
            .model("dashscope:qwen-plus")
            .stateStore(new InMemoryAgentStateStore())
            .permissionContext(permCtx);

    public static void main(String[] args) {
        RuntimeContext ctx = RuntimeContext.builder()
                .userId("alice")  //配置了用户id，可以区分当前使用Agent的用户
                .sessionId("session-001") //会话id，面试房间的UUID，配置到这里，每一个房间都是独立的会话。
                .put("自定义key","自定义值") //metadata，元数据，可以再正常对话之前，额外封装一些自定义的数据进入，那里要用自己取出来用
                .build();
        //第一个demo，实现非流式的输出
//        firstDemo(ctx);
        //第二个demo，实现流式输出
//        while (true)
//        secondDemo(ctx);
        //第三个demo，结构化输出
//        thirdDemo(ctx);
        // 人工介入示例
        forthDemo(ctx);
    }

    private static void forthDemo(RuntimeContext ctx) {
        Toolkit toolkit = new Toolkit();
        toolkit.registerTool(new WeatherGet());
        // 注册工具写再运行时
        ReActAgent agent = AGENT_BUILDER.toolkit(toolkit)
                .build();
        Msg result = agent.call("查询成都天气如何",ctx)
                .block();
        // 有ctx 运行时上下文参数
        AgentState agentState = agent.getAgentState(ctx);

        // 3. 检查是否需要用户确认
        if (result != null && result.getGenerateReason() == GenerateReason.PERMISSION_ASKING) {
            // 从返回的 Msg 中提取待确认的 ToolUseBlock
            List<ContentBlock> content = result.getContent();
            List<Msg> context = agentState.getContext(); // 找个context就是我们要用的下方的content
            //askingTools的集合中，全是等待用户确认的工具集合
            List<ToolUseBlock> askingTools = content.stream()
                    .filter(b -> b instanceof ToolUseBlock) //过滤ToolUserBlock类型 【待确认的工具类型】
                    .map(ToolUseBlock.class::cast) // 类型强转 ToolUseBlock
                    .filter(t -> t.getState() == ToolCallState.ASKING) //过滤出等待ASKING状态的工具
                    .toList();
            // 向用户展示 这个是控制台展示
            askingTools.forEach(t -> System.out.println("Pending: " + t.getName() + " " + t.getInput()));
            // 这里再做什么？还是要获取 askingTools 这个 List<ToolUseBlock> ？？核心难点！
            Scanner scanner = new Scanner(System.in);
            System.out.print("请输入true或者false:");
            boolean approved = scanner.nextBoolean();
            List<ConfirmResult> confirmResults =
                    askingTools.stream()
                            .map(t -> new ConfirmResult(approved, t))
                            .toList();
            Msg resumeMsg = Msg.builder()
                    .name("user")
                    .role(MsgRole.USER)
                    .textContent(approved?"approved":"denied")
                    .metadata(Map.of(Msg.METADATA_CONFIRM_RESULTS, confirmResults))
                    .build();
            Msg finalResult = agent.call(List.of(resumeMsg)).block();
            System.out.println(finalResult.getTextContent());
        }
    }

    //jdk17的快速构建类和自动提供写入数据@Data效果
    public record WeatherResponse(String location, String temperature, String condition) {}

    private static void thirdDemo(RuntimeContext ctx) {
        // 定义输出结构
        Msg result = AGENT_BUILDER.build().call(List.of(new UserMessage("成都天气如何？")), WeatherResponse.class).block();

// 从结果中取出强类型数据
        WeatherResponse weather = result.getStructuredData(WeatherResponse.class);
        System.out.println(weather);
        System.out.println(weather.location());      // "San Francisco"
        System.out.println(weather.temperature());   // "18°C"
    }

    private static void secondDemo(RuntimeContext ctx) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("请输入问题：");
        String next = scanner.next();

        //返回值FLux 支持对象，多次连续输出。
        Flux<AgentEvent> agentEventFlux = AGENT_BUILDER.build().streamEvents(new UserMessage(next), ctx);
        //doOnNext 接收的是 AgentEvent对象。
        //doOnNext不会订阅流，只是把流中的数据，拿出来看一下，又给它放回去，常用打印日志！
        agentEventFlux.doOnNext(event -> { //event就是 AgentEvent
            // type属性：AI输出的事件，事件非常的多
            if (event.getType() == AgentEventType.TEXT_BLOCK_DELTA) {
                // 模型返回的流式文本片段 —— 追加到界面或标准输出
                System.out.print(((TextBlockDeltaEvent) event).getDelta());
            } else if (event.getType() == AgentEventType.TOOL_CALL_START) {
                // 智能体即将调用工具 —— 展示调用信息
                System.out.println("\n[tool] " + ((ToolCallStartEvent) event).getToolCallName());
            }
            // 其他事件：思考块、工具结果、回复结束等
        }).subscribe();
        // 这个玩意再订阅流
//                    .blockLast();
    }

    private static void firstDemo(RuntimeContext ctx) {
        // 以前SpringAI用过：
        try (ReActAgent agent = AGENT_BUILDER.build()) {
            //非流式  Mono类：只能输出一个对象，流一次。 Flux流：多个对象 一直流式输出，
            Mono<Msg> call = agent.call("当前目录有哪些文件？", ctx);
            //call本身也是一个流式输出，Mono 再4阶段的Gateway中，可以看到这个Mono。
            Msg result = (Msg) call.block();//  block底层会自动执行，subcribe，这个函数会异步订阅这个流，让流执行。block还有一个作用，阻塞的作用，同步方法。
            System.out.println(result.getTextContent());
        }
    }
}