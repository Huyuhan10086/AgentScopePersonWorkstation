package com.woniuxy;

import com.woniuxy.utils.juhe.WeatherGet;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.agent.RuntimeContext;
import io.agentscope.core.event.ConfirmResult;
import io.agentscope.core.message.*;
import io.agentscope.core.permission.*;
import io.agentscope.core.state.AgentState;
import io.agentscope.core.state.InMemoryAgentStateStore;
import io.agentscope.core.tool.Toolkit;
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
        // 人工介入示例
        forthDemo(ctx);
    }

    private static void forthDemo(RuntimeContext ctx) {
        Toolkit toolkit = new Toolkit();
        toolkit.registerTool(new WeatherGet());
        // 注册工具写再运行时
        Msg result = AGENT_BUILDER.toolkit(toolkit)
                .build()
                .call(new UserMessage("查询成都天气如何"))
                .block();
        // 3. 检查是否需要用户确认
        if (result != null && result.getGenerateReason() == GenerateReason.PERMISSION_ASKING) {
            // 从返回的 Msg 中提取待确认的 ToolUseBlock
            List<ContentBlock> content = result.getContent();
            //askingTools的集合中，全是等待用户确认的工具集合
            List<ToolUseBlock> askingTools = content.stream()
                    .filter(b -> b instanceof ToolUseBlock) //过滤ToolUserBlock类型 【待确认的工具类型】
                    .map(ToolUseBlock.class::cast) // 类型强转 ToolUseBlock
                    .filter(t -> t.getState() == ToolCallState.ASKING) //过滤出等待ASKING状态的工具
                    .toList();
            // 向用户展示 这个是控制台展示
            askingTools.forEach(t -> System.out.println("Pending: " + t.getName() + " " + t.getInput()));
            // 这里再做什么？还是要获取 askingTools 这个 List<ToolUseBlock> ？？核心难点！
            //可选改成控制台输入！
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
            Msg finalResult = AGENT_BUILDER.toolkit(toolkit)
                    .build().call(List.of(resumeMsg)).block();
            System.out.println(finalResult.getTextContent());
        }
    }
}