package com.woniuxy.entity.vo;

import com.woniuxy.entity.InterviewPO;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class InterviewVO {

    private String id;
    private String interviewType;
    private String status;
    private LocalDateTime createTime;
    private String report;
    private Long questionId;

    public static InterviewVO po2Vo(InterviewPO interview) {
        return InterviewVO.builder()
                .id(interview.getId())
                .interviewType(interview.getInterviewType())
                .status(interview.getStatus())
                .createTime(interview.getCreateTime())
                .report(interview.getReport())
                .questionId(interview.getQuestionId())
                .build();
    }
}
