package com.woniuxy.entity;

import jakarta.persistence.MappedSuperclass;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@MappedSuperclass  //JPA自动更新表，需要添加这个注解，才会创建这几个字段到数据库中！
public class BaseEntity implements Serializable {
    private Long creator; //创建人id
    private Long updater; //更新用户id
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
