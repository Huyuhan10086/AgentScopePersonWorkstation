package com.woniuxy.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Builder
@Table(name = "userinfo") //表名 自动帮你创建表面
@AllArgsConstructor
@NoArgsConstructor
public class UserPO{
    @Id   //主键
    @GeneratedValue(strategy = GenerationType.IDENTITY) //主键的生成策略 IDENTITY自增,TABLE 用第二张主键表来存储userinfo的主键
    private Long id;
    @Column(nullable = false, unique = true) //字段属性的大小，是否唯一等效果
    private String username;
    private String password;
    private String nickname;
    private int age;
    /** 邮箱：用于邮箱注册和验证码 */
    @Column(nullable = false, unique = true)
    private String email;
    /** 账号状态：1-正常 0-禁用 */
    private Integer status;

}
