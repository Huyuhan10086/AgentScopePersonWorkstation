package com.woniuxy.entity.dto;

import lombok.Data;

import java.util.List;


@Data
public class ChatDTO {
    String requestId;
    String text;
    boolean plan;
    private Boolean approved;  //人工介入选项
    private List<Long> selectedIds;  //人工介入，选择了多个 AI回复的消息
}
