package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 菜品口味实体类
 * 对应数据库dish_flavor表，用于存储菜品的口味信息
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DishFlavor implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 口味ID，主键
     */
    private Long id;

    /**
     * 菜品ID，关联dish表
     */
    private Long dishId;

    /**
     * 口味名称，如：辣度、甜度等
     */
    private String name;

    /**
     * 口味数据列表（JSON格式字符串），如：["微辣","中辣","重辣"]
     */
    private String value;

}