package com.woniuxy.service;

import com.woniuxy.entity.dto.ChatDTO;
import reactor.core.publisher.Flux;

public interface AgentService {
    Flux<?> chat(ChatDTO chatDTO) throws IllegalAccessException;
}
