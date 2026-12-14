package com.woniuxy.entity.vo;

import lombok.Data;

import java.util.List;

@Data
public class RoomPage {
    private List<InterviewVO> content;
    private long totalPages;
    private long totalElements;
}
