package com.woniuxy.service;

import com.woniuxy.entity.dto.InterviewDTO;
import com.woniuxy.entity.vo.InterviewVO;
import com.woniuxy.entity.vo.RoomVO;
import com.woniuxy.entity.vo.RoomPage;

import java.util.List;

public interface InterviewService {
    InterviewVO create(InterviewDTO dto);

    List<InterviewVO> mine();

    RoomPage minePage(InterviewDTO dto);

    RoomVO getRoom(String id);

    InterviewVO update(String id, InterviewDTO dto);

    void delete(String id);
}
