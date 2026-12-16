package com.woniuxy.tools;

import io.agentscope.core.permission.PermissionContextState;
import io.agentscope.core.permission.PermissionDecision;
import io.agentscope.core.tool.ToolBase;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;


public class ChooseQuestionTool extends ToolBase {
    public static final String TOOL_NAME ="chooseQuestion";
    public ChooseQuestionTool() {
        /**
         * "tools": [  #本地提供的工具
         *     #第一个工具
         *     {
         *       "type": "function",  #固定值，表示函数，现在有点点变化
         *       "function": {
         *         "name": "get_current_weather",  # 方法名或者@Tool(name="get_current_weather"，required=true)
         *         "description": "Get the current weather for a location",
         *         "parameters": {
         *           "type": "object", #固定值，后面要用
         *           "properties": {
         *             # public String getCurrentWeather(String location,String format){}
         *             "location": {  #第一个参数名字 @ToolParm(description="")
         *               "type": "string",   #类型
         *               "description": "The location to get the weather for, e.g. San Francisco, CA"
         *             },
         *             "format": {
         *               "type": "string",
         *               "description": "The format to return the weather in, e.g. 'celsius' or 'fahrenheit'",
         *               "enum": ["celsius", "fahrenheit"]  #限制第二个参数的入参具体的值
         *             }
         *           },
         *           "required": ["location", "format"]  #必填，默认
         *         }
         *       }
         *     }
         *   ]
         */
        super(ToolBase.builder()
                .name(TOOL_NAME)
                .description("请选择面试的基础方向问题，等待用户选择")
                .inputSchema(Map.of( //参考上面的json的parameters 来写！ 写 需要接收的工具参数！
                        "type", "object", // 固定值，json就要封装这个东西
                        "properties",Map.of("userChoise",Map.of("type","string")),    //"userChoise": {  "type": "string"}  #属性字段
                        "required", List.of("userChoise")
                ))
                .readOnly(false)
                .externalTool(true)
                .concurrencySafe(true)
        );
    }

    @Override
    public Mono<PermissionDecision> checkPermissions(Map<String, Object> toolInput, PermissionContextState context) {
        // 需求：后端提供具体的选项给人选，没有拒绝的情况！
        //这里权限展示不写！ 下面的默认方案 passthrough
        return Mono.just(PermissionDecision.allow("这个工具直接放行"));
    }
}
