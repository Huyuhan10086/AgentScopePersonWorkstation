package com.woniuxy.entity.vo;

import lombok.Data;

import java.util.List;

@Data
public class RoomVO {
    private InterviewVO interview;
    private List<RoundVO> rounds;
}