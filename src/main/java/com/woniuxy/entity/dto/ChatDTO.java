
package com.woniuxy.entity.dto;

import lombok.Data;

@Data
public class ChatDTO {
    String requestId;
    String text;
    boolean plan;
}