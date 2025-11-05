package com.sky.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.io.Serializable;

/**
 * 员工数据传输对象
 * 用于接收和传递员工信息，主要用于新增和修改员工时的数据传输
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class EmployeeDTO implements Serializable {

    /**
     * 员工ID，修改时必填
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

}
