
package com.woniuxy.entity.dto;

import lombok.Data;

@Data
public class ChatDTO {
    String requestId;
    String text;
    boolean plan;
    private Boolean approved; //前端回传的，就是点击后的 Boolean 包装类 默认值 null。
}