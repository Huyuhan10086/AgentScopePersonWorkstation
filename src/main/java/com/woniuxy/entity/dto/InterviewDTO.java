package com.woniuxy.entity.dto;

import lombok.Data;

@Data
public class InterviewDTO {
    private String interviewType;
    private Long questionId;

    private String keyword = "";
    private Integer page = 0;
    private Integer size = 10;
}