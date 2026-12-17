package com.woniuxy.middleware;

import io.agentscope.core.agent.Agent;
import io.agentscope.core.agent.RuntimeContext;
import io.agentscope.core.event.AgentEvent;
import io.agentscope.core.event.ToolResultEndEvent;
import io.agentscope.core.middleware.AgentInput;
import io.agentscope.core.middleware.MiddlewareBase;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;

import java.util.function.Function;


@Slf4j
public class InterviewMeddleware implements MiddlewareBase {
    @Override
    public Flux<AgentEvent> onAgent(Agent agent, RuntimeContext ctx, AgentInput input, Function<AgentInput, Flux<AgentEvent>> next) {
        log.info("【面试记录：】{}开始执行",agent.getName());
        //next.apply(input)，类似拦截器return true;放行
        //next 是函数的执行过程！
        return next.apply(input).doOnNext(agentEvent -> { //doNoNext不会消费流
            // 如果工具输出结束，无论成功还是失败
            if(agentEvent instanceof ToolResultEndEvent event){
                log.info("【面试工具调用记录：】{} 智能体执行，工具名 = {}，调用状态 = {}",
                        agent.getName(),event.getToolCallName(),event.getState());
            }
        });
    }
}