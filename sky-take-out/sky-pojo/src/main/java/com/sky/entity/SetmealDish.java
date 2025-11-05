package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 套餐菜品关联实体类
 * 对应数据库setmeal_dish表，用于存储套餐和菜品的关联关系
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SetmealDish implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 关联ID，主键
     */
    private Long id;

    /**
     * 套餐ID，关联setmeal表
     */
    private Long setmealId;

    /**
     * 菜品ID，关联dish表
     */
    private Long dishId;

    /**
     * 菜品名称（冗余字段，便于查询时直接获取）
     */
    private String name;

    /**
     * 菜品原价
     */
    private BigDecimal price;

    /**
     * 份数（该菜品在套餐中的数量）
     */
    private Integer copies;
}
