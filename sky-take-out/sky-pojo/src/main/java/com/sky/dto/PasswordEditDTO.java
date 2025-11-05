package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 密码修改数据传输对象
 * 用于接收员工修改密码的请求参数
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
public class PasswordEditDTO implements Serializable {

    /**
     * 员工ID
     */
    private Long empId;

    /**
     * 旧密码（未加密）
     */
    private String oldPassword;

    /**
     * 新密码（未加密）
     */
    private String newPassword;

}
