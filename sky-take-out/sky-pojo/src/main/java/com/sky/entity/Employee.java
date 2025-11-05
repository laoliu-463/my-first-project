package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 员工实体类
 * 对应数据库employee表，用于存储员工的基本信息
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Employee implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 员工ID，主键
     */
    private Long id;

    /**
     * 用户名，用于登录，唯一
     */
    private String username;

    /**
     * 员工姓名
     */
    private String name;

    /**
     * 密码，使用BCrypt加密存储
     */
    private String password;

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
     * 账号状态，0-禁用，1-启用
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 创建人ID
     */
    private Long createUser;

    /**
     * 更新人ID
     */
    private Long updateUser;

}
