package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 分类分页查询数据传输对象
 * 用于接收分类分页查询的请求参数
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
public class CategoryPageQueryDTO implements Serializable {

    /**
     * 页码，从1开始
     */
    private int page;

    /**
     * 每页显示记录数
     */
    private int pageSize;

    /**
     * 分类名称（可选，用于模糊查询）
     */
    private String name;

    /**
     * 分类类型（可选，1-菜品分类，2-套餐分类）
     */
    private Integer type;

}
