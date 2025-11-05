package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 员工分页查询数据传输对象
 * 用于接收员工分页查询的请求参数
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
public class EmployeePageQueryDTO implements Serializable {

    /**
     * 员工姓名（可选，用于模糊查询）
     */
    private String name;

    /**
     * 页码，从1开始
     */
    private int page;

    /**
     * 每页显示记录数
     */
    private int pageSize;

}
