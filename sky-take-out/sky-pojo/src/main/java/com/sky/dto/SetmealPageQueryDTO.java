package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 套餐分页查询数据传输对象
 * 用于接收套餐分页查询的请求参数
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
public class SetmealPageQueryDTO implements Serializable {

    /**
     * 页码，从1开始
     */
    private int page;

    /**
     * 每页显示记录数
     */
    private int pageSize;

    /**
     * 套餐名称（可选，用于模糊查询）
     */
    private String name;

    /**
     * 分类ID（可选，用于精确查询）
     */
    private Integer categoryId;

    /**
     * 套餐状态（可选，0-停售，1-起售）
     */
    private Integer status;

}
