package com.woniuxy.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "interview") //表名
public class InterviewPO extends BaseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    // 面试类型
    @Column(name = "type")
    private String interviewType;
    private Long businessId;
    private Long questionId;
    private String status = "READY";
    @Lob
    private String report;
}
