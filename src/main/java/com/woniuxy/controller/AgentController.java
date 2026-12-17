package com.woniuxy.controller;

import com.woniuxy.entity.dto.ChatDTO;
import com.woniuxy.service.AgentService;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;


@RestController
@RequestMapping("/work")
@AllArgsConstructor
public class AgentController {
    private final AgentService agentService;

    /**
     * produces = MediaType.TEXT_EVENT_STREAM_VALUE  这个配置就是SSE
     * @param chatDTO
     * @return Flux<?>  这个问号就是 AgentEvent AI流式输出封装的消息对象
     */
    @PostMapping(value = "assistant",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<?> chat(@RequestBody ChatDTO chatDTO) throws IllegalAccessException {
        // 我直到要传什么进去，返回什么东西，但是并不清楚逻辑是怎样的。
        return agentService.chat(chatDTO);
    }
}
