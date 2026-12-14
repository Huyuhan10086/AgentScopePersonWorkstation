package com.woniuxy;

import io.agentscope.core.ReActAgent;
import io.agentscope.core.agent.RuntimeContext;
import io.agentscope.core.event.AgentEventType;
import io.agentscope.core.event.TextBlockDeltaEvent;
import io.agentscope.core.event.ToolCallStartEvent;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.UserMessage;
import io.agentscope.core.tool.Toolkit;
import java.util.List;

public class AgentTest {

    public static void main(String[] args) {
        record WeatherResponse(String location, String temperature, String condition) {}
        ReActAgent agent =
                ReActAgent.builder()
                        .name("my_agent")
                        .sysPrompt("你是一个有帮助的助手。")
                        // 自动读取环境变量 DASHSCOPE_API_KEY
                        .model("dashscope:qwen-plus")
                        .toolkit(new Toolkit())
                        .build();


        Msg result = agent.call(List.of(new UserMessage("旧金山天气如何？")), WeatherResponse.class).block();

    // 从结果中取出强类型数据
        WeatherResponse weather = result.getStructuredData(WeatherResponse.class);
        System.out.println(weather.location());      // "San Francisco"
        System.out.println(weather.temperature());   // "18°C"
        agent.streamEvents(new UserMessage("帮我把今天的关键点列三条。"))
                .doOnNext(event -> {
                    if (event.getType() == AgentEventType.TEXT_BLOCK_DELTA) {
                        // 模型返回的流式文本片段 —— 追加到界面或标准输出
                        System.out.print(((TextBlockDeltaEvent) event).getDelta());
                    } else if (event.getType() == AgentEventType.TOOL_CALL_START) {
                        // 智能体即将调用工具 —— 展示调用信息
                        System.out.println("\n[tool] " + ((ToolCallStartEvent) event).getToolCallName());
                    }
                    // 其他事件：思考块、工具结果、回复结束等
                })
                .blockLast();

        UserMessage msg = new UserMessage("今天天气怎么样？");
        result = agent.call(List.of(msg), RuntimeContext.empty()).block();
        System.out.println(result.getTextContent());
    }
}