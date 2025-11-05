package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * 对应数据库user表，用于存储微信用户的基本信息
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID，主键
     */
    private Long id;

    /**
     * 微信用户唯一标识
     */
    private String openid;

    /**
     * 用户姓名
     */
    private String name;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 性别，0-女，1-男
     */
    private String sex;

    /**
     * 身份证号
     */
    private String idNumber;

    /**
     * 用户头像URL
     */
    private String avatar;

    /**
     * 注册时间
     */
    private LocalDateTime createTime;
}
